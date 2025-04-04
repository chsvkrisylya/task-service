package habittracker.taskservice.unit.test.mainapp.model.pomodoro;

import habittracker.taskservice.mainapp.model.pomodoro.Pomodoro;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class PomodoroUnitTest {

    @Test
    void testShouldInitializeFieldsWithDefaultValues() {
        Pomodoro pomodoro = new Pomodoro();

        assertThat(pomodoro.getId()).isZero();
        assertThat(pomodoro.getTask()).isNull();
        assertThat(pomodoro.getStartTime()).isNull();
        assertThat(pomodoro.getEndTime()).isNull();
        assertThat(pomodoro.getStatus()).isNull();
    }

    @Test
    void testShouldSetAndGetFieldsCorrectly() {
        Pomodoro pomodoro = new Pomodoro();
        Task task = new Task();
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusMinutes(25);

        pomodoro.setId(1);
        pomodoro.setTask(task);
        pomodoro.setStartTime(startTime);
        pomodoro.setEndTime(endTime);
        pomodoro.setStatus(Status.STARTED);

        assertThat(pomodoro.getId()).isEqualTo(1);
        assertThat(pomodoro.getTask()).isEqualTo(task);
        assertThat(pomodoro.getStartTime()).isEqualTo(startTime);
        assertThat(pomodoro.getEndTime()).isEqualTo(endTime);
        assertThat(pomodoro.getStatus()).isEqualTo(Status.STARTED);
    }

    @Test
    void testShouldReturnTrueForEqualPomodoros() {
        Pomodoro pomodoro1 = new Pomodoro();
        Pomodoro pomodoro2 = new Pomodoro();

        Task task = new Task();
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusMinutes(25);

        pomodoro1.setId(1);
        pomodoro1.setTask(task);
        pomodoro1.setStartTime(startTime);
        pomodoro1.setEndTime(endTime);
        pomodoro1.setStatus(Status.STARTED);

        pomodoro2.setId(1);
        pomodoro2.setTask(task);
        pomodoro2.setStartTime(startTime);
        pomodoro2.setEndTime(endTime);
        pomodoro2.setStatus(Status.STARTED);

        assertThat(pomodoro1).isEqualTo(pomodoro2);
    }

    @Test
    void testShouldReturnSameHashCodeForEqualPomodoros() {
        Pomodoro pomodoro1 = new Pomodoro();
        Pomodoro pomodoro2 = new Pomodoro();

        Task task = new Task();
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusMinutes(25);

        pomodoro1.setId(1);
        pomodoro1.setTask(task);
        pomodoro1.setStartTime(startTime);
        pomodoro1.setEndTime(endTime);
        pomodoro1.setStatus(Status.STARTED);

        pomodoro2.setId(1);
        pomodoro2.setTask(task);
        pomodoro2.setStartTime(startTime);
        pomodoro2.setEndTime(endTime);
        pomodoro2.setStatus(Status.STARTED);

        assertThat(pomodoro1.hashCode()).isEqualTo(pomodoro2.hashCode());
    }

    @Test
    void testShouldReturnFalseForDifferentPomodoros() {
        Pomodoro pomodoro1 = new Pomodoro();
        Pomodoro pomodoro2 = new Pomodoro();

        pomodoro1.setId(1);
        pomodoro2.setId(2);

        assertThat(pomodoro1).isNotEqualTo(pomodoro2);
    }
}