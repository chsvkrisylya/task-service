package habittracker.taskservice.unit.test.controller;

import habittracker.taskservice.mainapp.controller.UIController;
import habittracker.taskservice.mainapp.model.task.CategoryManager;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.model.task.TaskManager;
import habittracker.taskservice.mainapp.pomodoro.Pomodoro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

class UIControllerUnitTest {

    private Pomodoro mockTimer;
    private TaskManager mockTaskManager;
    private UIController uiController;
    private CategoryManager mockCategoryManager;
    private Task task1;
    private Task task2;

    @BeforeEach
    public void setUp() {
        // Создаем моки для PomodoroTimer и TaskManager
        mockTimer = mock(Pomodoro.class);
        mockTaskManager = mock(TaskManager.class);
        mockCategoryManager = mock(CategoryManager.class);

        when(mockTimer.getWorkDuration()).thenReturn(25);
        when(mockTimer.getBreakDurationFirst()).thenReturn(5);
        when(mockTimer.getNCycles()).thenReturn(4);

        task1 = mock(Task.class);
        when(task1.getName()).thenReturn("Task 1");
        when(task1.getCategory()).thenReturn("Work");
        when(task1.getStatus()).thenReturn(Status.COMPLETE);

        task2 = mock(Task.class);
        when(task2.getName()).thenReturn("Task 2");
        when(task2.getCategory()).thenReturn("Work");
        when(task2.getStatus()).thenReturn(Status.READY);

        List<Task> tasks = new ArrayList<>();
        tasks.add(task1);
        tasks.add(task2);

        when(mockTaskManager.getTasks()).thenReturn(tasks);
        when(mockCategoryManager.filterTasksByCategory(anyList(), eq("Work"))).thenReturn(tasks);

        // Мокируем метод addTask, чтобы он изменял список задач
        doAnswer(invocation -> {
            tasks.add(invocation.getArgument(0)); // Добавляем задачу в список
            return null;
        }).when(mockTaskManager).addTask(any(Task.class));

        // Мокируем метод removeTask, чтобы он удалял задачу из списка
        doAnswer(invocation -> {
            tasks.remove(invocation.getArgument(0)); // Удаляем задачу из списка
            return null;
        }).when(mockTaskManager).removeTask(any(Task.class));

        // Создаем UIController с моками
        uiController = new UIController(mockTimer, mockTaskManager, mockCategoryManager);
    }

    @Test
    void testDisplayCategory() {
        uiController.displayTasksByCategory("Work");

        // Проверка, что filterTasksByCategory был вызван с нужной категорией
        verify(mockCategoryManager).filterTasksByCategory(anyList(), eq("Work"));
    }

    @Test
    void testDisplayTimer() {
        // Вызов метода
        uiController.displayTimer();

        // Проверяем, что методы getWorkDuration, getBreakDurationFirst и getNCycles были вызваны
        verify(mockTimer).getWorkDuration();
        verify(mockTimer).getBreakDurationFirst();
        verify(mockTimer).getNCycles();
    }

    @Test
    void testDisplayTasks() {
        // Проверяем, что displayTasks выводит задачи
        uiController.displayTasks();
        verify(mockTaskManager).getTasks();  // Проверяем, что getTasks был вызван
    }

    @Test
    void testStartTimer() {
        // Проверяем, что метод startTimer работает правильно
        uiController.startTimer();

        // Убеждаемся, что startTimer() был вызван один раз
        verify(mockTimer, times(1)).startTimer();
    }

    @Test
    void testStopTimer() {
        // Проверяем, что метод stopTimer работает правильно
        uiController.stopTimer();

        // Убеждаемся, что stopTimer() был вызван один раз
        verify(mockTimer, times(1)).stopTimer();
    }

    @Test
    void testResetTimer() {
        // Проверяем, что метод resetTimer работает правильно
        uiController.resetTimer();

        // Убеждаемся, что resetTimer() был вызван один раз
        verify(mockTimer, times(1)).resetTimer();
    }

    @Test
    void testAddTask() {
        // Добавляем задачу через UIController
        uiController.addTaskToManager(task1);

        // Убеждаемся, что addTask был вызван один раз
        verify(mockTaskManager, times(1)).addTask(task1);
    }

    @Test
    void testRemoveTask() {

        assertThat(mockTaskManager.getTasks()).contains(task1);

        // Вызываем метод удаления
        uiController.removeTaskFromManager(task1);

        // Проверяем, что removeTask вызван с правильным аргументом
        verify(mockTaskManager, times(1)).removeTask(task1);
    }
}

