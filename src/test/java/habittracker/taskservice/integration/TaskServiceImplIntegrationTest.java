package habittracker.taskservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.taskservice.mainapp.dto.TaskDTO;
import habittracker.taskservice.mainapp.exception.TaskNotFoundException;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.repository.TaskRepository;
import habittracker.taskservice.mainapp.service.TaskService;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.lifecycle.Startables;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@AutoConfigureMockMvc
@Transactional
class TaskServiceImplIntegrationTest {

    @Container
    public static PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:latest")
            .withDatabaseName("testDb")
            .withUsername("test")
            .withPassword("test");

    static {
        DockerClientFactory.instance().client();
    }

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("TASK_SERVER_NAME", () -> "TaskTrackerService");
        registry.add("spring.datasource.task-service-db.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.task-service-db.username", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.task-service-db.password", postgreSQLContainer::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ObjectMapper objectMapper;

    private Task testTask;
    private Task testTask2;

    private TaskDTO testTaskDTO;

    @BeforeAll
    static void localEnv() {
        Startables.deepStart(postgreSQLContainer);

        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @BeforeEach
    void setUp() {
        testTask = new Task();
        testTask.setName("Test Task");
        testTask.setCategory("Test Category");
        testTask.setPomodoroCount(1);
        testTask.setUserId(3L);
        testTask.setDescription("Test Description");

        testTask2 = new Task();
        testTask2.setName("Test Task2");
        testTask2.setCategory("Test Category");
        testTask2.setPomodoroCount(2);
        testTask2.setUserId(4L);
        testTask2.setDescription("Test Description");

        testTaskDTO = new TaskDTO();
        testTaskDTO.setName("Test DTO");
        testTaskDTO.setDescription("Test Description");
        testTaskDTO.setUserId(1L);

        List<Task> tasks = new ArrayList<>();
        tasks.add(testTask);
        tasks.add(testTask2);

        taskRepository.saveAll(tasks);
    }

    @AfterEach
    void afterTests() {
        taskRepository.deleteAll();
    }

    @Test
    void getAllTasks() {
        List<Task> taskList = taskService.getAllTasks();

        assertThat(taskList).hasSize(2);
        assertThat(taskRepository.findAll()).hasSize(2);
        assertThat(taskList).extracting(Task::getName).containsExactlyInAnyOrder("Test Task", "Test Task2");
    }

    @Test
    void saveTask() {
        Task testTask3 = new Task();
        testTask3.setName("Test Task3");
        testTask3.setDescription("Test Description3");
        Task savedTask = taskService.saveTask(testTask3);

        assertEquals(3, taskRepository.count());

        assertThat(savedTask).isNotNull();
        assertThat(savedTask.getName()).isEqualTo("Test Task3");
        assertThat(savedTask.getDescription()).isEqualTo("Test Description3");

        // Проверка, что задача доступна в репозитории
        assertThat(taskRepository.findById(savedTask.getId())).isPresent();
        assertThat(taskRepository.findById(savedTask.getId()).get().getName()).isEqualTo("Test Task3");
    }

    @Test
    void getTaskById() {
        Task task = taskService.getTaskById(testTask.getId());

        assertThat(task).isNotNull();
        assertThat(task.getId()).isEqualTo(testTask.getId());
        assertThat(task.getName()).isEqualTo("Test Task");
        assertThat(task.getDescription()).isEqualTo("Test Description");
    }

    @Test
    void getTaskByIdTaskThrowNotFound() {
        // Проверка, что выбрасывается исключение, если задача не найдена
        int invalidId = 999; // ID, который не существует
        assertThatThrownBy(() -> taskService.getTaskById(invalidId))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("Task with id = " + invalidId + " not found");
    }

    @Test
    void getTaskByName() {
        Task task = taskService.getTaskByName("Test Task");

        assertThat(task).isNotNull();
        assertThat(task.getId()).isEqualTo(testTask.getId());
        assertThat(task.getName()).isEqualTo("Test Task");
        assertThat(task.getDescription()).isEqualTo("Test Description");
    }

    @Test
    void getTaskByNameThrowNotFound() {
        String invalidName = "Invalid Name";

        assertThatThrownBy(() -> taskService.getTaskByName(invalidName))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("Task with name = " + invalidName + " not found");
    }

    @Test
    void updateTask() {
        Task newTask = new Task();
        newTask.setName("New Task");
        newTask.setDescription("New Task Description");

        Task result = taskService.updateTask(testTask.getId(), newTask);

        // Проверка результатов
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testTask.getId());
        assertThat(result.getName()).isEqualTo("New Task");
        assertThat(result.getDescription()).isEqualTo("New Task Description");

        // Проверка, что задача обновлена в репозитории
        Task foundTask = taskRepository.findById(testTask.getId()).orElse(null);
        assertThat(foundTask).isNotNull();
        assertThat(foundTask.getName()).isEqualTo("New Task");
        assertThat(foundTask.getDescription()).isEqualTo("New Task Description");
    }

    @Test
    void updateTaskThrowNotFound() {
        int invalidId = 999;
        assertThatThrownBy(() -> taskService.updateTask(invalidId, testTask2))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("Task with id = " + invalidId + " not found");
    }

    @Test
    void deleteTaskById() {
        taskService.deleteTaskById(testTask.getId());

        assertThat(taskRepository.count()).isEqualTo(1);
        assertThat(taskRepository.findAll()).isNotEmpty();
        assertThat(taskRepository.findById(testTask.getId())).isEmpty();
    }

    @Test
    void deleteTaskByIdThrowNotFound() {
        int invalidId = 999;

        assertThatThrownBy(() -> taskService.deleteTaskById(invalidId))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("Task with id = " + invalidId + " not found");
    }
}
