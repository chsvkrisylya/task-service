package habittracker.taskservice.unit.test.mainapp.model.task;

import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.model.task.TaskManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.assertj.core.api.Assertions.assertThat;

class TaskManagerUnitTest {

    private TaskManager taskManager;
    private Task task1;
    private Task task2;

    @BeforeEach
    void setUp() {
        taskManager = new TaskManager();
        task1 = new Task();
        task2 = new Task();
    }

    @Test
    void givenNewTaskManagerWhenInitializedThenTasksListIsEmpty() {
        assertThat(taskManager.getTasks()).isEmpty();
    }

    @Test
    void givenEmptyTaskManagerWhenTasksAddedThenListIsNotEmpty() {
        taskManager.addTask(task1);
        taskManager.addTask(task2);
        assertThat(taskManager.getTasks()).isNotEmpty();
    }

    @Test
    void givenEmptyTaskManagerWhenTwoTasksAddedThenListSizeIsTwo() {
        taskManager.addTask(task1);
        taskManager.addTask(task2);
        assertThat(taskManager.getTasks()).hasSize(2);
    }

    @Test
    void givenEmptyTaskManagerWhenTaskAddedThenFirstElementMatches() {
        taskManager.addTask(task1);
        assertThat(taskManager.getTasks().getFirst()).isEqualTo(task1);
    }

    @Test
    void givenEmptyTaskManagerWhenTwoTasksAddedThenListContainsBoth() {
        taskManager.addTask(task1);
        taskManager.addTask(task2);
        assertThat(taskManager.getTasks()).containsExactly(task1, task2);
    }

    @Test
    void givenTaskManagerWithTasksWhenAllRemovedThenListIsEmpty() {
        taskManager.addTask(task1);
        taskManager.addTask(task2);
        taskManager.removeTask(task1);
        taskManager.removeTask(task2);
        assertThat(taskManager.getTasks()).isEmpty();
    }

}