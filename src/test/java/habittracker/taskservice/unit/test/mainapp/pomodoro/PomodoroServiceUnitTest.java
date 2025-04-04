package habittracker.taskservice.unit.test.mainapp.pomodoro;

import habittracker.taskservice.mainapp.pomodoro.Pomodoro;
import habittracker.taskservice.mainapp.pomodoro.PomodoroService;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.io.File;

import static org.mockito.Mockito.verify;

@ActiveProfiles("local")
@SpringBootTest(classes = PomodoroService.class)
class PomodoroServiceUnitTest {

    @Autowired
    private PomodoroService pomodoroService;

    @MockBean
    private Scheduler scheduler;

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @Test
    void scheduleTimerTest() throws SchedulerException {
        Pomodoro pomodoroTimer = new Pomodoro("test", 20, 5, 10, 15, 1, 4);
        pomodoroService.schedule(new Pomodoro("test", 20, 5, 10, 15, 1, 4));
        verify(scheduler).scheduleJob(pomodoroTimer.getJob(), pomodoroTimer.getTrigger());
    }

    @Test
    void pauseTimerTest() throws SchedulerException {
        pomodoroService.pause("test");
        verify(scheduler).pauseJob(new JobKey("test"));
    }

    @Test
    void resumeTimerTest() throws SchedulerException {
        pomodoroService.resume("test");
        verify(scheduler).resumeJob(new JobKey("test"));
    }

    @Test
    void stopTimerTest() throws SchedulerException {
        pomodoroService.stop("test");
        verify(scheduler).deleteJob(new JobKey("test"));
    }

    @AfterEach
    void stopScheduler() throws SchedulerException {
        scheduler.shutdown();
    }
}
