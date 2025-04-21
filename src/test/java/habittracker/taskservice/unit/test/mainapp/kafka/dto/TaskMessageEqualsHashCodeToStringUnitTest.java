package habittracker.taskservice.unit.test.mainapp.kafka.dto;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class TaskMessageEqualsHashCodeToStringUnitTest {
    @Test
    void testEqualsAndHashCode() {
        TaskMessage taskMessage1 = new TaskMessage("123", "Test Task", "IN_PROGRESS");
        TaskMessage taskMessage2 = new TaskMessage("123", "Test Task", "IN_PROGRESS");
        TaskMessage taskMessage3 = new TaskMessage("124", "Another Task", "COMPLETED");

        assertThat(taskMessage2).isEqualTo(taskMessage1);
        assertThat(taskMessage3).isNotEqualTo(taskMessage1);

        assertThat(taskMessage2.hashCode()).hasSameHashCodeAs(taskMessage1.hashCode());
        assertThat(taskMessage3.hashCode()).isNotEqualTo(taskMessage1.hashCode());
    }

    @Test
    void testToString() {
        TaskMessage taskMessage = new TaskMessage("123", "Test Task", "IN_PROGRESS");
        String result = taskMessage.toString();

        assertThat(result).isNotNull();
        assertThat(result).contains("123");
        assertThat(result).contains("Test Task");
        assertThat(result).contains("IN_PROGRESS");
    }
}
