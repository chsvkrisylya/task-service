package habittracker.taskservice.integration.actuator.controller;

import habittracker.taskservice.TaskServiceApplication;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(classes = TaskServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("local")
@AutoConfigureMockMvc
class ActuatorControllerIntegrationTest {

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:latest")
            .withDatabaseName("task-service-db")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
        registry.add("management.server.port", () ->
                System.getProperty("TASK_SERVICE_ACTUATOR_PORT", "8081"));
        registry.add("server.port", () -> System.getProperty("TASK_SERVER_PORT", "0"));
    }

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = System.getProperty("user.dir");

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @Autowired
    private TestRestTemplate restTemplate;

    private final String actuatorPort = System.getProperty("TASK_SERVICE_ACTUATOR_PORT", "8081");

    @Test
    void givenAppInfoConfiguredWhenActuatorInfoCalledThenContainsAppVersionAndName() {
        String url = "http://localhost:" + actuatorPort + "/actuator/info";
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        String body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(body)
                .as("Check if version info is present")
                .contains("\"mainInfo\"", "\"metrics\"")
                .contains("\"applicationName\":\"task-service\"") // Имя приложения
                .contains("\"appVersion\":\"0.0.1-SNAPSHOT\""); // Версия
    }
}
