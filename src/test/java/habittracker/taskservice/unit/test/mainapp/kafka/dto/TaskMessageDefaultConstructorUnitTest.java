package habittracker.taskservice.unit.test.mainapp.kafka.dto;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class TaskMessageDefaultConstructorUnitTest {

    @Test
    void testDefaultConstructor() {
        TaskMessage taskMessage = new TaskMessage();
        assertNotNull(taskMessage);
        assertNull(taskMessage.getTaskId());
        assertNull(taskMessage.getTaskDescription());
        assertNull(taskMessage.getStatus());
    }

}
