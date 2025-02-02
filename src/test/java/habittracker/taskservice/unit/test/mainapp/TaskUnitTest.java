package habittracker.taskservice.unit.test.mainapp;

import habittracker.taskservice.mainapp.model.task.Task;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class TaskUnitTest {

    @Test
    void equalsAndHashCodeSameObjectsTest() {
        Task task1 = Task.builder().id(1).name("task1").description("task description").nCycles(1).breakDuration(1)
                .build();
        Task task2 = Task.builder().id(1).name("task1").description("task description").nCycles(1).breakDuration(1)
                .build();

        assertEquals(task1, task2, "Равны");
        assertEquals(task1.hashCode(), task2.hashCode(), "И по хэшу");
    }

    @Test
    void equalsAndHashCodeDifferentObjectsTest() {
        Task task1 = Task.builder().id(1).name("task1").description("task description").nCycles(1).breakDuration(1)
                .build();
        Task task2 = Task.builder().id(2).name("task2").description("task description2").nCycles(2).breakDuration(2)
                .build();

        assertNotEquals(task1, task2, "Не равны");
        assertNotEquals(task1.hashCode(), task2.hashCode(), "И по хэшу");
    }

    @Test
    void equalsNullTest() {
        Task task = new Task();

        assertNotEquals(null, task, "Не равен нуллу");
    }

    @Test
    void equalsDifferentClass() {
        Task task = new Task();
        String task2 = "1";

        assertNotEquals(task, task2, "Не равны с другими классами");
    }
}
