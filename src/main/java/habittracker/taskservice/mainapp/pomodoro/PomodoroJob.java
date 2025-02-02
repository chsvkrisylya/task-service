package habittracker.taskservice.mainapp.pomodoro;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.service.TaskService;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Класс PomodoroJob реализует метод execute() для Job:
 * обновляет посекундный счётчик;
 * исходя из его значения уведомляет о состоянии Pomodoro.
 */

@Component
public class PomodoroJob implements Job {

    private final KafkaTemplate<String, TaskMessage> kafkaTemplate;
    private final TaskService taskService;

    @Autowired
    public PomodoroJob(KafkaTemplate<String, TaskMessage> kafkaTemplate, TaskService taskService) {
        this.kafkaTemplate = kafkaTemplate;
        this.taskService = taskService;
    }

    /**
     *Извлекает из контекста DataMap и по ключу "pomodata" получает Pomodoro.
     *Обновляет счётчик Pomodoro (.increase()) и делает то, что нужно,
     *исходя из его значения:
     *По завершении циклов работы/перерыва обновляет состояние Pomodoro
     *и отправляет соответствующее сообщение в топик "pomodoro";
     *По завершении задачи обновляет статус задачи в БД.
     */
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        try {
            JobDataMap dataMap = context.getJobDetail().getJobDataMap();
            Pomodoro tomato = (Pomodoro) dataMap.get("pomodata");
            tomato.increase();
            
            if (tomato.getCount() == 1) {
                // Получаем текущее состояние задачи
                String taskIdString = context.getJobDetail().getKey().getName(); // taskId как строка
                int taskId = Integer.parseInt(taskIdString); // Преобразуем в int
                Task task = taskService.getTaskById(taskId); // Получаем задачу по ID
                
                // Создаем сообщение TaskMessage
                TaskMessage message = new TaskMessage(
                        taskIdString, // taskId как String
                        task.getDescription(), // taskDescription как String
                        task.getStatus().toString() // status как String
                );
                
                // Отправляем сообщение в топик
                kafkaTemplate.send("pomodoro", message);
                
                if (tomato.getStage() == Stage.DONE) {
                    task.setStatus(Status.COMPLETE);
                    task.setStopDate(LocalDateTime.now());
                    taskService.updateTask(taskId, task); // Передаем taskId как int
                }
            }
        } catch (Exception e) {
            // Оборачиваем исключения в более специфичные для Quartz
            throw new JobExecutionException("Execution error", e);
        }
    }
}