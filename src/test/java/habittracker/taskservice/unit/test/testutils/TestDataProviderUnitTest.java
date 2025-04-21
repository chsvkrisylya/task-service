package habittracker.taskservice.unit.test.testutils;

import habittracker.taskservice.mainapp.dto.TaskDTO;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

public class TestDataProviderUnitTest {

    @Test
    void testGetTask1() {
        Task task = getTask1();

        assertThat(task).isNotNull();
        assertThat(task.getId()).isEqualTo(1);
        assertThat(task.getDescription()).isEqualTo("testDescription1");
        assertThat(task.getName()).isEqualTo("testName1");
        assertThat(task.getStatus()).isEqualTo(Status.STARTED);
        assertThat(task.getWorkDuration()).isEqualTo(20);
        assertThat(task.getBreakDurationFirst()).isEqualTo(5);
        assertThat(task.getBreakDurationSecond()).isEqualTo(10);
        assertThat(task.getNCycles()).isEqualTo(2);
        assertThat(task.getStartDate()).isEqualTo(LocalDateTime.parse("2024-10-13T00:00:00.000"));
        assertThat(task.getStopDate()).isEqualTo(LocalDateTime.parse("2024-10-13T00:00:00.000"));
        assertThat(task.getUserId()).isEqualTo(1L);
    }

    @Test
    void testGetTask2() {
        Task task = getTask2();

        assertThat(task).isNotNull();
        assertThat(task.getId()).isEqualTo(2);
        assertThat(task.getDescription()).isEqualTo("testDescription2");
        assertThat(task.getName()).isEqualTo("testName2");
        assertThat(task.getStatus()).isEqualTo(Status.STOPPED);
        assertThat(task.getWorkDuration()).isEqualTo(20);
        assertThat(task.getBreakDurationFirst()).isEqualTo(5);
        assertThat(task.getBreakDurationSecond()).isEqualTo(10);
        assertThat(task.getNCycles()).isEqualTo(3);
        assertThat(task.getStartDate()).isEqualTo(LocalDateTime.parse("2024-10-13T00:00:00.000"));
        assertThat(task.getStopDate()).isEqualTo(LocalDateTime.parse("2024-10-13T00:00:00.000"));
        assertThat(task.getUserId()).isEqualTo(2L);
    }

    @Test
    void testGetDTO() {
        TaskDTO taskDTO = getDTO();

        assertThat(taskDTO).isNotNull();
        assertThat(taskDTO.getName()).isEqualTo("testName1");
        assertThat(taskDTO.getDescription()).isEqualTo("testDescription1");
        assertThat(taskDTO.getWorkDuration()).isEqualTo(20);
        assertThat(taskDTO.getBreakDurationFirst()).isEqualTo(5);
        assertThat(taskDTO.getBreakDurationSecond()).isEqualTo(10);
        assertThat(taskDTO.getNCycles()).isEqualTo(2);
        assertThat(taskDTO.getUserId()).isEqualTo(1L);
    }

    // Вспомогательные методы
    public static Task getTask1() {
        Task task = new Task();
        task.setId(1);
        task.setDescription("testDescription1");
        task.setName("testName1");
        task.setStatus(Status.STARTED);
        task.setWorkDuration(20);
        task.setBreakDurationFirst(5);
        task.setBreakDurationSecond(10);
        task.setNCycles(2);
        task.setStartDate(LocalDateTime.parse("2024-10-13T00:00:00.000"));
        task.setStopDate(LocalDateTime.parse("2024-10-13T00:00:00.000"));
        task.setUserId(1L);
        return task;
    }

    public static Task getTask2() {
        Task task = new Task();
        task.setId(2);
        task.setDescription("testDescription2");
        task.setName("testName2");
        task.setStatus(Status.STOPPED);
        task.setWorkDuration(20);
        task.setBreakDurationFirst(5);
        task.setBreakDurationSecond(10);
        task.setNCycles(3);
        task.setStartDate(LocalDateTime.parse("2024-10-13T00:00:00.000"));
        task.setStopDate(LocalDateTime.parse("2024-10-13T00:00:00.000"));
        task.setUserId(2L);
        return task;
    }

    public static TaskDTO getDTO() {
        TaskDTO taskDTO = new TaskDTO();
        taskDTO.setName("testName1");
        taskDTO.setDescription("testDescription1");
        taskDTO.setWorkDuration(20);
        taskDTO.setBreakDurationFirst(5);
        taskDTO.setBreakDurationSecond(10);
        taskDTO.setNCycles(2);
        taskDTO.setUserId(1L);
        return taskDTO;
    }
}