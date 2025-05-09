package habittracker.taskservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.repository.TaskRepository;
import habittracker.taskservice.mainapp.service.TaskServiceImpl;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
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

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@AutoConfigureMockMvc
@Transactional
class TaskControllerIntegrationTest {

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
    private TaskServiceImpl taskServiceImpl;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EntityManager entityManager;

    private Task testTask;
    private Task testTask2;

    @BeforeAll
    static void localEnv() {
        Startables.deepStart(postgreSQLContainer);

        String dotenvPath = System.getProperty("user.dir");

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @BeforeEach
    void setUp() {
        entityManager.createNativeQuery("TRUNCATE TABLE task RESTART IDENTITY").executeUpdate();
        MockitoAnnotations.openMocks(this);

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

        List<Task> tasks = new ArrayList<>();
        tasks.add(testTask);
        tasks.add(testTask2);

        tasks.forEach(i -> taskServiceImpl.saveTask(i));
    }

    @AfterEach
    void afterTests() {
        taskRepository.deleteAll(); // Очистка базы после каждого теста
    }

    @Test
    void getAllTasks() {
        List<Task> taskList = taskRepository.findAll();

        assertThat(taskList).hasSize(2);
        assertThat(taskRepository.findAll()).hasSize(2);
    }

    @Test
    void getAllTasksWhenBdHaveOneTask() throws Exception {
        mockMvc.perform(get("/tasks")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test Task"));
    }

    @Test
    void saveTask() throws Exception {
        String testJson = "{\"name\":\"Test DTO\", \"description\":\"Test Description\"}";

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(testJson))
                .andExpect(jsonPath("$.name").value("Test DTO"))
                .andExpect(jsonPath("$.description").value("Test Description"));
        // Проверка, что задача действительно сохранена в базе данных
        assertThat(taskRepository.count()).isEqualTo(3);
    }

    @Test
    void getTaskById() throws Exception {
        mockMvc.perform(get("/tasks/{id}", testTask.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testTask.getId()))
                .andExpect(jsonPath("$.name").value("Test Task"))
                .andExpect(jsonPath("$.description").value("Test Description"));
    }

    @Test
    void getTaskByIdNotFound() throws Exception {
        mockMvc.perform(get("/tasks/{id}", 999))  //Задаем Id которого не существует
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$").value("Task with id = " + 999 + " not found"));
    }

    @Test
    void updateTaskById() throws Exception {
        Task testTask3 = new Task();
        testTask3.setName("Test Task3");
        testTask3.setDescription("Test Description3");
        int id = taskServiceImpl.saveTask(testTask3).getId();

        Task testTask4 = new Task();
        testTask4.setName("Test Task4");
        testTask4.setDescription("Test Description4");

        mockMvc.perform(put("/tasks/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testTask4)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value(testTask4.getName()))
                .andExpect(jsonPath("$.description").value(testTask4.getDescription()));
    }

    @Test
    void updateTaskByIdNotFound() throws Exception {
        Task testTask3 = new Task();
        testTask3.setName("Test Task3");

        mockMvc.perform(put("/tasks/{id}", 999)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTask3)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$").value("Task with id = " + 999 + " not found"));
    }

    @Test
    void deleteTask() throws Exception {
        int id = taskServiceImpl.saveTask(testTask).getId();

        mockMvc.perform(delete("/tasks/{id}", id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tasks/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$").value("Task with id = " + id + " not found"));
    }

    @Test
    void deleteTaskFailed() throws Exception {
        int invalidId = 999;

        mockMvc.perform(delete("/tests/{id}", invalidId))
                .andExpect(status().isNotFound());
    }
}