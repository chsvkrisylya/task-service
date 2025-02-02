package habittracker.taskservice.unit.test.mainapp.kafka.dto;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskMessageEqualsHashCodeToStringUnitTest {
    @Test
    void testEqualsAndHashCode() {
        TaskMessage taskMessage1 = new TaskMessage("123", "Test Task", "IN_PROGRESS");
        TaskMessage taskMessage2 = new TaskMessage("123", "Test Task", "IN_PROGRESS");
        TaskMessage taskMessage3 = new TaskMessage("124", "Another Task", "COMPLETED");

        assertEquals(taskMessage1, taskMessage2);
        assertNotEquals(taskMessage1, taskMessage3);

        assertEquals(taskMessage1.hashCode(), taskMessage2.hashCode());
        assertNotEquals(taskMessage1.hashCode(), taskMessage3.hashCode());
    }

    @Test
    void testToString() {
        TaskMessage taskMessage = new TaskMessage("123", "Test Task", "IN_PROGRESS");
        String result = taskMessage.toString();

        assertNotNull(result);
        assertTrue(result.contains("123"));
        assertTrue(result.contains("Test Task"));
        assertTrue(result.contains("IN_PROGRESS"));
    }
}
