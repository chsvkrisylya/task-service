package habittracker.taskservice.unit.test.mainapp.kafka.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskMessageSerializationUnitTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testSerialization() throws Exception {
        TaskMessage taskMessage = new TaskMessage("123", "Test Task", "IN_PROGRESS");
        String json = objectMapper.writeValueAsString(taskMessage);
        Assertions.assertNotNull(json);
        Assertions.assertTrue(json.contains("\"taskId\":\"123\""));
        Assertions.assertTrue(json.contains("\"taskDescription\":\"Test Task\""));
        Assertions.assertTrue(json.contains("\"status\":\"IN_PROGRESS\""));
    }

    @Test
    void testDeserialization() throws Exception {
        String json = "{\"taskId\":\"123\",\"taskDescription\":\"Test Task\",\"status\":\"IN_PROGRESS\"}";
        TaskMessage taskMessage = objectMapper.readValue(json, TaskMessage.class);
        Assertions.assertNotNull(taskMessage);
        assertEquals("123", taskMessage.getTaskId());
        assertEquals("Test Task", taskMessage.getTaskDescription());
        assertEquals("IN_PROGRESS", taskMessage.getStatus());
    }
}
