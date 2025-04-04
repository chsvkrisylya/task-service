package habittracker.taskservice.integration;

import habittracker.taskservice.mainapp.controller.UIController;
import habittracker.taskservice.mainapp.model.task.CategoryManager;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.TaskManager;
import habittracker.taskservice.mainapp.pomodoro.Pomodoro;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.lifecycle.Startables;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@AutoConfigureMockMvc
@Transactional
class UIControllerIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRESQL_CONTAINER = new PostgreSQLContainer<>("postgres:latest")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("TASK_SERVER_NAME", () -> "TaskTrackerService");
        registry.add("spring.datasource.task-service-db.url", POSTGRESQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.task-service-db.username", POSTGRESQL_CONTAINER::getUsername);
        registry.add("spring.datasource.task-service-db.password", POSTGRESQL_CONTAINER::getPassword);
    }

    @Mock
    private Pomodoro mockTimer;

    @Mock
    private TaskManager mockTaskManager;

    @Mock
    private CategoryManager mockCategoryManager;

    private UIController uiController;

    @BeforeAll
    static void localEnv() {
        Startables.deepStart(POSTGRESQL_CONTAINER);

        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        uiController = new UIController(mockTimer, mockTaskManager, mockCategoryManager);
    }

    @Test
    void testDisplayTasks() {
        Task task1 = Task.builder()
                .name("Task 1")
                .status(Status.READY)
                .build();
        Task task2 = Task.builder()
                .name("Task 2")
                .status(Status.COMPLETE)
                .build();

        when(mockTaskManager.getTasks()).thenReturn(Arrays.asList(task1, task2));

        uiController.displayTasks();

        List<Task> tasks = mockTaskManager.getTasks();
        assertThat(tasks).hasSize(2)
                .extracting(Task::getName)
                .containsExactlyInAnyOrder("Task 1", "Task 2");
    }

    @Test
    void testDisplayTasksByCategory() {
        String category = "Work";
        Task task1 = Task.builder()
                .name("Task 1")
                .status(Status.READY)
                .category(category)
                .build();
        Task task2 = Task.builder()
                .name("Task 2")
                .status(Status.COMPLETE)
                .category(category)
                .build();
        List<Task> tasks = Arrays.asList(task1, task2);
        when(mockTaskManager.getTasks()).thenReturn(tasks);
        when(mockCategoryManager.filterTasksByCategory(tasks, category)).thenReturn(tasks);

        uiController.displayTasksByCategory(category);

        verify(mockTaskManager, times(1)).getTasks();
        verify(mockCategoryManager, times(1)).filterTasksByCategory(tasks, category);
    }

    @Test
    void testDisplayTimer() {
        when(mockTimer.getWorkDuration()).thenReturn(25);
        when(mockTimer.getBreakDurationFirst()).thenReturn(5);
        when(mockTimer.getNCycles()).thenReturn(4);

        uiController.displayTimer();

        verify(mockTimer, times(1)).getWorkDuration();
        verify(mockTimer, times(1)).getBreakDurationFirst();
        verify(mockTimer, times(1)).getNCycles();
    }

    @Test
    void testStartTimer() {
        doNothing().when(mockTimer).startTimer();

        uiController.startTimer();

        verify(mockTimer, times(1)).startTimer();
    }

    @Test
    void testStopTimer() {
        doNothing().when(mockTimer).stopTimer();

        uiController.stopTimer();

        verify(mockTimer, times(1)).stopTimer();
    }

    @Test
    void testResetTimer() {
        doNothing().when(mockTimer).resetTimer();

        uiController.resetTimer();

        verify(mockTimer, times(1)).resetTimer();
    }

    @Test
    void testAddTaskToManager() {
        Task task = Task.builder()
                .name("New Task")
                .status(Status.READY)
                .build();

        uiController.addTaskToManager(task);

        verify(mockTaskManager, times(1)).addTask(task);
    }

    @Test
    void testRemoveTaskFromManager() {
        Task task = Task.builder()
                .name("Task to Remove")
                .status(Status.READY)
                .build();

        uiController.removeTaskFromManager(task);

        verify(mockTaskManager, times(1)).removeTask(task);
    }

    @Test
    void testStartTimerHandlesException() {
        doThrow(new RuntimeException("Ошибка запуска таймера")).when(mockTimer).startTimer();

        uiController.startTimer();

        verify(mockTimer, times(1)).startTimer();
    }

    @Test
    void testStopTimerHandlesException() {
        doThrow(new RuntimeException("Ошибка остановки таймера")).when(mockTimer).stopTimer();

        uiController.stopTimer();

        verify(mockTimer, times(1)).stopTimer();
    }

    @Test
    void testResetTimerHandlesException() {
        doThrow(new RuntimeException("Ошибка сброса таймера")).when(mockTimer).resetTimer();

        uiController.resetTimer();

        verify(mockTimer, times(1)).resetTimer();
    }
}
