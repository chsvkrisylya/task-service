package habittracker.taskservice;

import io.github.cdimascio.dotenv.Dotenv;
import lombok.Generated;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Основной класс TaskServiceApplication.
 */
@SpringBootApplication
@EnableCaching
public class TaskServiceApplication {

    /**
     * Метод для запуска TaskServiceApplication.
     * @param args - _
     */
    @Generated
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure()
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));

        SpringApplication.run(TaskServiceApplication.class, args);
    }

}
