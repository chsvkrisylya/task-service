package habittracker.taskservice.unit.test.mainapp;

import habittracker.taskservice.mainapp.model.task.Task;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class TaskUnitTest {

    @Test
    void equalsAndHashCodeSameObjectsTest() {
        Task task1 = Task.builder()
                .id(1).name("task1").description("task description").nCycles(1)
                .breakDurationFirst(1).breakDurationSecond(2)
                .build();
        Task task2 = Task.builder()
                .id(1).name("task1").description("task description").nCycles(1)
                .breakDurationFirst(1).breakDurationSecond(2)
                .build();

        assertThat(task2)
                .withFailMessage("Равны").isEqualTo(task1);
        assertThat(task2.hashCode())
                .withFailMessage("И по хэшу")
                .hasSameHashCodeAs(task1.hashCode());
    }

    @Test
    void equalsAndHashCodeDifferentObjectsTest() {
        Task task1 = Task.builder().id(1).name("task1").description("task description").nCycles(1)
                .breakDurationFirst(1).breakDurationSecond(1)
                .build();
        Task task2 = Task.builder().id(2).name("task2").description("task description2").nCycles(2)
                .breakDurationFirst(2).breakDurationSecond(2)
                .build();

        assertThat(task2).withFailMessage("Не равны").isNotEqualTo(task1);
        assertThat(task2.hashCode())
                .withFailMessage("И по хэшу")
                .isNotEqualTo(task1.hashCode());
    }

    @Test
    void equalsNullTest() {
        Task task = new Task();

        assertThat(task).withFailMessage("Не равен нуллу").isNotNull();
    }

    @Test
    void equalsDifferentClass() {
        Task task = new Task();
        String task2 = "1";

        assertThat(task2)
                .withFailMessage("Не равны с другими классами")
                .isNotEqualTo(task);
    }
}
