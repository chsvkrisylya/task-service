package habittracker.taskservice.unit.test.testutils;

import habittracker.taskservice.mainapp.dto.TaskDTO;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestDataProviderUnitTest {

    @Test
    void testGetTask1() {
        Task task = getTask1();

        assertNotNull(task);
        assertEquals(1, task.getId());
        assertEquals("testDescription1", task.getDescription());
        assertEquals("testName1", task.getName());
        assertEquals(Status.STARTED, task.getStatus());
        assertEquals(20, task.getWorkDuration());
        assertEquals(5, task.getBreakDuration());
        assertEquals(2, task.getNCycles());
        assertEquals(LocalDateTime.parse("2024-10-13T00:00:00.000"), task.getStartDate());
        assertEquals(LocalDateTime.parse("2024-10-13T00:00:00.000"), task.getStopDate());
        assertEquals(1L, task.getUserId());
    }

    @Test
    void testGetTask2() {
        Task task = getTask2();

        assertNotNull(task);
        assertEquals(2, task.getId());
        assertEquals("testDescription2", task.getDescription());
        assertEquals("testName2", task.getName());
        assertEquals(Status.STOPPED, task.getStatus());
        assertEquals(20, task.getWorkDuration());
        assertEquals(5, task.getBreakDuration());
        assertEquals(3, task.getNCycles());
        assertEquals(LocalDateTime.parse("2024-10-13T00:00:00.000"), task.getStartDate());
        assertEquals(LocalDateTime.parse("2024-10-13T00:00:00.000"), task.getStopDate());
        assertEquals(2L, task.getUserId());
    }

    @Test
    void testGetDTO() {
        TaskDTO taskDTO = getDTO();

        assertNotNull(taskDTO);
        assertEquals("testName1", taskDTO.getName());
        assertEquals("testDescription1", taskDTO.getDescription());
        assertEquals(20, taskDTO.getWorkDuration());
        assertEquals(5, taskDTO.getBreakDuration());
        assertEquals(2, taskDTO.getNCycles());
        assertEquals(1L, taskDTO.getUserId());
    }

    // Вспомогательные методы
    public static Task getTask1() {
        Task task = new Task();
        task.setId(1);
        task.setDescription("testDescription1");
        task.setName("testName1");
        task.setStatus(Status.STARTED);
        task.setWorkDuration(20);
        task.setBreakDuration(5);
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
        task.setBreakDuration(5);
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
        taskDTO.setBreakDuration(5);
        taskDTO.setNCycles(2);
        taskDTO.setUserId(1L);
        return taskDTO;
    }
}