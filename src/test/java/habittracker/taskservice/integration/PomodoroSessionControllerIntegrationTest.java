package habittracker.taskservice.integration;

import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.repository.TaskRepository;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("local")
@TestMethodOrder(OrderAnnotation.class)
@Transactional
class PomodoroSessionControllerIntegrationTest {

    @Container
    public static final PostgreSQLContainer<?> POSTGRESQL_CONTAINER = new PostgreSQLContainer<>("postgres:latest")
            .withDatabaseName("testDb")
            .withUsername("test")
            .withPassword("test");

    static {
        DockerClientFactory.instance().client();
    }

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("TASK_SERVER_NAME", () -> "TaskTrackerService");
        registry.add("spring.datasource.task-service-db.url", POSTGRESQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.task-service-db.username", POSTGRESQL_CONTAINER::getUsername);
        registry.add("spring.datasource.task-service-db.password", POSTGRESQL_CONTAINER::getPassword);
    }

    @BeforeAll
    static void localEnv() {
        Startables.deepStart(POSTGRESQL_CONTAINER);

        String dotenvPath = System.getProperty("user.dir");

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private EntityManager entityManager;

    private Task testTask;

    @BeforeEach
    void setUp() {
        entityManager.createNativeQuery("TRUNCATE TABLE task RESTART IDENTITY").executeUpdate();
        testTask = new Task();
        testTask.setName("Test Task");
        testTask.setStatus(Status.READY);
        testTask.setWorkDuration(25);
        testTask.setBreakDurationFirst(5);
        testTask.setBreakDurationSecond(10);
        testTask.setNCycles(4);
        testTask = taskRepository.save(testTask);
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        taskRepository.deleteAll();
        Thread.sleep(100);
    }

    @Test
    @Order(1)
    void shouldStartPomodoro() throws Exception {
        mockMvc.perform(post("/tasks/{id}/pomodoro/start", testTask.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Task started"));

        Task updatedTask = taskRepository.findById(testTask.getId()).orElseThrow();
        assertThat(updatedTask.getStatus()).isEqualTo(Status.STARTED);
    }

    @Test
    @Order(2)
    void shouldPausePomodoro() throws Exception {
        testTask.setStatus(Status.STARTED);
        taskRepository.save(testTask);

        mockMvc.perform(post("/tasks/{id}/pomodoro/pause", testTask.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Task paused"));

        Task updatedTask = taskRepository.findById(testTask.getId()).orElseThrow();
        assertThat(updatedTask.getStatus()).isEqualTo(Status.PAUSED);
    }

    @Test
    @Order(3)
    void shouldResumePomodoro() throws Exception {
        testTask.setStatus(Status.PAUSED);
        taskRepository.save(testTask);

        mockMvc.perform(post("/tasks/{id}/pomodoro/resume", testTask.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Task resumed"));

        Task updatedTask = taskRepository.findById(testTask.getId()).orElseThrow();
        assertThat(updatedTask.getStatus()).isEqualTo(Status.RESUMED);
    }

    @Test
    @Order(4)
    void shouldStopPomodoro() throws Exception {
        testTask.setStatus(Status.STARTED);
        taskRepository.save(testTask);

        mockMvc.perform(post("/tasks/{id}/pomodoro/stop", testTask.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Task stopped"));

        Task updatedTask = taskRepository.findById(testTask.getId()).orElseThrow();
        assertThat(updatedTask.getStatus()).isEqualTo(Status.STOPPED);
    }

    @Test
    @Order(5)
    void shouldReturnConflictIfTaskAlreadyRunning() throws Exception {
        Task runningTask = new Task();
        runningTask.setName("Running Task");
        runningTask.setStatus(Status.STARTED);
        runningTask.setWorkDuration(25);
        runningTask.setBreakDurationFirst(5);
        runningTask.setBreakDurationSecond(10);
        runningTask.setNCycles(4);
        runningTask = taskRepository.save(runningTask);

        mockMvc.perform(post("/tasks/{id}/pomodoro/start", runningTask.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(content().string("Task is already running"));
    }

    @Test
    @Order(6)
    void shouldReturnNotFoundIfTaskDoesNotExist() throws Exception {
        int nonExistentTaskId = -1;

        mockMvc.perform(post("/tasks/{id}/pomodoro/start", nonExistentTaskId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
