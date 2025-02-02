package habittracker.taskservice.unit.test.mainapp.kafka.dto;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskMessageSetterGetterUnitTest {

    @Test
    void testSetGetAllValues() {
        TaskMessage taskMessage = new TaskMessage();

        taskMessage.setTaskId("123");
        taskMessage.setTaskDescription("Test Task");
        taskMessage.setStatus("IN_PROGRESS");

        assertEquals("123", taskMessage.getTaskId());
        assertEquals("Test Task", taskMessage.getTaskDescription());
        assertEquals("IN_PROGRESS", taskMessage.getStatus());
    }
}
