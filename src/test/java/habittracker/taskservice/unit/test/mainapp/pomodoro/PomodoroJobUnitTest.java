package habittracker.taskservice.unit.test.mainapp.pomodoro;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.pomodoro.Pomodoro;
import habittracker.taskservice.mainapp.pomodoro.PomodoroJob;
import habittracker.taskservice.mainapp.pomodoro.Stage;
import habittracker.taskservice.mainapp.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.JobKey;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PomodoroJobUnitTest {
    @Mock
    private KafkaTemplate<String, TaskMessage> kafkaTemplate;
    
    @Mock
    private TaskService taskService;
    
    @Mock
    private JobDetail jobDetail;
    
    @Mock
    private JobExecutionContext jobExecutionContext;
    
    @InjectMocks
    private PomodoroJob pomodoroJob;
    
    private Pomodoro pomodoro;
    private JobDataMap jobDataMap;
    
    @BeforeEach
    void setUp() {
        Task task = new Task(1, "testTask", "Test description", Status.PAUSED, "testCategory",
                "testTimeAdded", 3, LocalDateTime.now(), LocalDateTime.now(),
                4, 5, 4, 4, 3, 4, 2L, null);
        pomodoro = new Pomodoro("Test", 5, 3, 5, 6, 2, 4);
        jobDataMap = new JobDataMap();
        jobDataMap.put("pomodata", pomodoro);
        
        // Общая настройка моков
        when(jobExecutionContext.getJobDetail()).thenReturn(jobDetail);
        when(jobExecutionContext.getJobDetail().getJobDataMap()).thenReturn(jobDataMap);
        lenient().when(jobDetail.getKey()).thenReturn(JobKey.jobKey("1"));
        lenient().when(taskService.getTaskById(1)).thenReturn(task);
    }
    
    @Test
    void shouldIncreasePomodoroCountWhenExecuted() throws JobExecutionException {
        pomodoroJob.execute(jobExecutionContext);
        assertThat(pomodoro.getCount())
                .withFailMessage("Pomodoro count should increase by 1 after execution")
                .isEqualTo(1);
    }
    
    @Test
    void shouldNotProcessIfPomodoroNotInFirstCycle() throws JobExecutionException {
        // Подготовка данных
        pomodoro.increase(); // Увеличиваем счётчик, чтобы он не равнялся 1
        
        // Выполнение метода
        pomodoroJob.execute(jobExecutionContext);
        
        // Проверяем, что KafkaTemplate и TaskService не вызывались
        verifyNoInteractions(kafkaTemplate);
        verifyNoInteractions(taskService);

        assertThat(pomodoro.getCount()).isEqualTo(2);
    }
    
    @Test
    void shouldSendTaskMessageToKafkaWhenExecuted() throws JobExecutionException {
        pomodoroJob.execute(jobExecutionContext);
        
        ArgumentCaptor<TaskMessage> messageCaptor = ArgumentCaptor.forClass(TaskMessage.class);
        verify(kafkaTemplate).send(eq("pomodoro"), messageCaptor.capture());
        
        TaskMessage capturedMessage = messageCaptor.getValue();
        assertThat(capturedMessage.getTaskId()).isEqualTo("1");
        assertThat(capturedMessage.getStatus()).isEqualTo(Status.PAUSED.name());
        assertThat(capturedMessage.getTaskDescription()).isEqualTo("Test description");
    }
    
    @Test
    void shouldUpdateTaskWhenStageIsDone() throws JobExecutionException {
        pomodoro.setStage(Stage.DONE);
        pomodoroJob.execute(jobExecutionContext);
        verify(taskService).updateTask(eq(1), any(Task.class));
    }
    
    @Test
    void shouldThrowJobExecutionExceptionIfTomatoIsNull() {
        jobDataMap.clear();
        jobDataMap.put("pomodata", null);

        assertThatThrownBy(() -> pomodoroJob.execute(jobExecutionContext))
                .isInstanceOf(JobExecutionException.class);
    }
    
    @Test
    void shouldThrowJobExecutionExceptionIfTaskIdCanNotParseToInt() {
        when(jobDetail.getKey()).thenReturn(JobKey.jobKey("sa"));

        assertThatThrownBy(() -> pomodoroJob.execute(jobExecutionContext))
                .isInstanceOf(JobExecutionException.class);
    }
    
    @Test
    void shouldThrowJobExecutionExceptionIfTaskNotExists() {
        when(jobDetail.getKey()).thenReturn(JobKey.jobKey("2"));

        assertThatThrownBy(() -> pomodoroJob.execute(jobExecutionContext))
                .isInstanceOf(JobExecutionException.class);
    }
    
    @Test
    void shouldThrowJobExecutionExceptionIfKafkaNotAvailable() {
        doThrow(KafkaException.class).when(kafkaTemplate).send(eq("pomodoro"), any(TaskMessage.class));

        assertThatThrownBy(() -> pomodoroJob.execute(jobExecutionContext))
                .isInstanceOf(JobExecutionException.class);    }
    
    @Test
    void shouldThrowJobExecutionExceptionIfTaskServiceFailed() {
        doThrow(IllegalArgumentException.class).when(taskService).updateTask(eq(1), any(Task.class));
        pomodoro.setStage(Stage.DONE);
        assertThatThrownBy(() -> pomodoroJob.execute(jobExecutionContext))
                .isInstanceOf(JobExecutionException.class);    }
}
