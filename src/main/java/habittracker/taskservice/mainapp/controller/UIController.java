package habittracker.taskservice.mainapp.controller;

import habittracker.taskservice.mainapp.model.task.CategoryManager;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.model.task.TaskManager;
import habittracker.taskservice.mainapp.pomodoro.Pomodoro;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Контроллер для управления задачами и таймером Pomodoro.
 */
@Data
@NoArgsConstructor
public class UIController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UIController.class);

    private Pomodoro timer;
    private TaskManager taskManager;
    private CategoryManager categoryManager;

    /**
     * Конструктор с параметрами для тестирования.
     *
     * @param mockTimer            мок таймера Pomodoro
     * @param mockTaskManager      мок менеджера задач
     * @param mockCategoryManager  мок менеджера категорий
     */
    public UIController(Pomodoro mockTimer, TaskManager mockTaskManager, CategoryManager mockCategoryManager) {
        this.timer = mockTimer;
        this.taskManager = mockTaskManager;
        this.categoryManager = mockCategoryManager;
    }

    private void logTasks(String header, List<Task> tasks) {
        LOGGER.info(header);
        for (Task task : tasks) {
            LOGGER.info("Задача: {}, Статус: {}", task.getName(), task.getStatus());
        }
    }

    /**
     * Отображает список задач.
     */
    public void displayTasks() {
        logTasks("Список задач:", taskManager.getTasks());
    }

    /**
     * Отображает задачи в указанной категории.
     *
     * @param category категория задач
     */
    public void displayTasksByCategory(String category) {
        List<Task> filteredTasks = categoryManager.filterTasksByCategory(taskManager.getTasks(), category);
        logTasks("Задачи в категории " + category + ":", filteredTasks);
    }

    /**
     * Отображает текущие настройки таймера.
     */
    public void displayTimer() {
        int workDuration = timer.getWorkDuration();
        int breakDuration = timer.getBreakDurationFirst();
        int nCycles = timer.getNCycles();

        String timerInfo = String.format("Работа: %d минут, Перерыв: %d минут, Циклы: %d",
                workDuration, breakDuration, nCycles);
        LOGGER.info("Таймер: {}", timerInfo);
    }

    /**
     * Запускает таймер.
     */
    public void startTimer() {
        try {
            timer.startTimer();
            LOGGER.info("Таймер запущен!");
        } catch (Exception e) {
            LOGGER.error("Ошибка при запуске таймера: {}", e.getMessage(), e);
        }
    }

    /**
     * Останавливает таймер.
     */
    public void stopTimer() {
        try {
            timer.stopTimer();
            LOGGER.info("Таймер остановлен.");
        } catch (Exception e) {
            LOGGER.error("Ошибка при остановке таймера: {}", e.getMessage(), e);
        }
    }

    /**
     * Сбрасывает и перезапускает таймер.
     */
    public void resetTimer() {
        try {
            timer.resetTimer();
            LOGGER.info("Таймер сброшен и перезапущен.");
        } catch (Exception e) {
            LOGGER.error("Ошибка при сбросе таймера: {}", e.getMessage(), e);
        }
    }

    /**
     * Добавляет задачу в менеджер задач.
     *
     * @param task задача для добавления
     */
    public void addTaskToManager(Task task) {
        taskManager.addTask(task);
        LOGGER.info("Задача добавлена: {}", task.getName());
    }

    /**
     * Удаляет задачу из менеджера задач.
     *
     * @param task задача для удаления
     */
    public void removeTaskFromManager(Task task) {
        taskManager.removeTask(task);
        LOGGER.info("Задача удалена: {}", task.getName());
    }
}