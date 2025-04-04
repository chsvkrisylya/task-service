package habittracker.taskservice.unit.test.mainapp.kafka.dto;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class TaskMessageDefaultConstructorUnitTest {

    @Test
    void testDefaultConstructor() {
        TaskMessage taskMessage = new TaskMessage();
        assertThat(taskMessage).isNotNull();
        assertThat(taskMessage.getTaskId()).isNull();
        assertThat(taskMessage.getTaskDescription()).isNull();
        assertThat(taskMessage.getStatus()).isNull();

    }

}
