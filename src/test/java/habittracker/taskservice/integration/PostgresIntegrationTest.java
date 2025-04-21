package habittracker.taskservice.integration;

import habittracker.taskservice.mainapp.dto.TaskDTO;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.repository.TaskRepository;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("dev")
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class PostgresIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("testDb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);
    }

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Autowired
    TaskRepository taskRepository;

    @Test
    void testEmptyGetAll() {
        assertThat(taskRepository.findAll()).isEmpty();
    }

    @Test
    void testNotEmptyGetAll() {
        List<Task> tasks = List.of(
                Task.builder().name("Test task 1").description("Desc 1").status(Status.READY).userId(1L).build(),
                Task.builder().name("Test task 2").description("Desc 2").status(Status.STARTED).userId(2L).build()
        );
        taskRepository.saveAll(tasks);

        assertThat(taskRepository.findAll()).hasSize(2);
    }

    @Test
    void testGetByIdNotFound() {
        Optional<Task> task = taskRepository.findById(999);
        assertThat(task).isEmpty();
    }

    @Test
    void testGetById() {
        Task task = taskRepository.save(
                Task.builder().name("Test task").description("Description").status(Status.STARTED).userId(1L).build()
        );

        Optional<Task> foundTask = taskRepository.findById(task.getId());
        assertThat(foundTask).isPresent();
        assertThat(foundTask.get().getName()).isEqualTo("Test task");
    }

    @Test
    void testCreateTask() {
        TaskDTO taskDTO = TaskDTO.builder()
                .name("Test Task")
                .description("Test Description")
                .workDuration(60)
                .breakDurationFirst(5)
                .breakDurationSecond(10)
                .nCycles(5)
                .userId(1L)
                .build();

        Task task = new Task();
        task.setName(taskDTO.getName());
        task.setDescription(taskDTO.getDescription());
        task.setWorkDuration(taskDTO.getWorkDuration());
        task.setBreakDurationFirst(taskDTO.getBreakDurationFirst());
        task.setBreakDurationSecond(taskDTO.getBreakDurationSecond());
        task.setNCycles(taskDTO.getNCycles());
        task.setUserId(taskDTO.getUserId());
        task.setStatus(Status.READY);

        Task savedTask = taskRepository.save(task);
        assertThat(savedTask).isNotNull();
        assertThat(savedTask.getId()).isPositive();
        assertThat(savedTask.getName()).isEqualTo(taskDTO.getName());
    }

    @Test
    void testDeleteTask() {
        Task task = taskRepository.save(
                Task.builder().name("Test task").description("Description").status(Status.READY).build()
        );

        taskRepository.deleteById(task.getId());

        Optional<Task> deletedTask = taskRepository.findById(task.getId());
        assertThat(deletedTask).isEmpty();
    }

    @Test
    void testUpdateTask() {
        taskRepository.deleteAll();
        Task task = taskRepository.save(
                Task.builder().name("Test task").description("Description").status(Status.READY).build()
        );

        task.setName("Updated Task");
        task.setDescription("Updated Desc");
        task.setStatus(Status.STARTED);
        Task updatedTask = taskRepository.save(task);

        assertThat(updatedTask.getName()).isEqualTo("Updated Task");
        assertThat(updatedTask.getDescription()).isEqualTo("Updated Desc");
        assertThat(updatedTask.getStatus()).isEqualTo(Status.STARTED);
    }

}
