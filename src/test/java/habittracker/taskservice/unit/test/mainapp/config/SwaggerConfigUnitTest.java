package habittracker.taskservice.unit.test.mainapp.config;

import habittracker.taskservice.mainapp.config.SwaggerConfig;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

 class SwaggerConfigUnitTest {
    @Test
    void testCusromOpenAPIBean() {
        try (var context = new AnnotationConfigApplicationContext(SwaggerConfig.class)) {

            // Проверяем, что бин не null
            OpenAPI openAPI = context.getBean(OpenAPI.class);
            assertThat(openAPI).as("OpenAPI bean должен быть создан").isNotNull();

            // Проверяем Info на корректность
            Info info = openAPI.getInfo();
            assertThat(info).as("Info должен быть установлен").isNotNull();
            assertThat(info.getTitle()).isEqualTo("TaskService API");
            assertThat(info.getDescription()).isEqualTo("API для операций с задачами и Pomodoro-таймером");
            assertThat(info.getVersion()).isEqualTo("1.0.0");
        }
    }
}
