package habittracker.taskservice.unit.test.mainapp.kafka.dto;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class TaskMessageSetterGetterUnitTest {

    @Test
    void testSetGetAllValues() {
        TaskMessage taskMessage = new TaskMessage();

        taskMessage.setTaskId("123");
        taskMessage.setTaskDescription("Test Task");
        taskMessage.setStatus("IN_PROGRESS");

        assertThat(taskMessage.getTaskId()).isEqualTo("123");
        assertThat(taskMessage.getTaskDescription()).isEqualTo("Test Task");
        assertThat(taskMessage.getStatus()).isEqualTo("IN_PROGRESS");
    }
}
