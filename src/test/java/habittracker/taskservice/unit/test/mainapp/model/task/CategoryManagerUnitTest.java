package habittracker.taskservice.unit.test.mainapp.model.task;

import habittracker.taskservice.mainapp.model.task.CategoryManager;
import habittracker.taskservice.mainapp.model.task.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class CategoryManagerUnitTest {
    private CategoryManager categoryManager;
    private static final String TEST_CATEGORY = "category";
    private static final String ANOTHER_CATEGORY = "nonMatchingCategory";
    private static final String EMPTY_CATEGORY = "";

    @BeforeEach
    void setUp() {
        categoryManager = new CategoryManager();
    }

    @Test
    void filterTasksByCategoryShouldReturnMatchingTasksIgnoringCase() {

        Task task1 = createTask(TEST_CATEGORY);
        Task task2 = createTask("CATEGORY");
        Task task3 = createTask("cAteGorY");
        Task nonMatchingTask = createTask(ANOTHER_CATEGORY);
        List<Task> tasks = List.of(task1, task2, task3, nonMatchingTask);

        List<Task> result = categoryManager.filterTasksByCategory(tasks, TEST_CATEGORY);

        assertThat(result).hasSize(3);
        assertThat(result).containsAll(List.of(task1, task2, task3));
    }

    @Test
    void filterTasksByCategoryWhenEmptyTaskListShouldReturnEmptyList() {
        List<Task> result = categoryManager.filterTasksByCategory(Collections.emptyList(), TEST_CATEGORY);

        assertThat(result).isEmpty();
    }

    @Test
    void filterTasksByCategoryWhenNoMatchingCategoryShouldReturnEmptyList() {
        List<Task> tasks = List.of(
                createTask(ANOTHER_CATEGORY),
                createTask(EMPTY_CATEGORY)
        );

        List<Task> result = categoryManager.filterTasksByCategory(tasks, TEST_CATEGORY);

        assertThat(result).isEmpty();
    }

    @Test
    void filterTasksByCategoryWhenTaskWithNullCategoryShouldBeExcluded() {
        Task taskWithNull = createTask(null);
        Task validTask = createTask(TEST_CATEGORY);
        List<Task> tasks = List.of(taskWithNull, validTask);

        List<Task> result = categoryManager.filterTasksByCategory(tasks, TEST_CATEGORY);

        assertThat(result).hasSize(1);
        assertThat(result).contains(validTask);
    }

    @Test
    void filterTasksByCategoryWhenFilterByNullCategoryShouldReturnTasksWithNull() {
        Task taskWithNull = createTask(null);
        Task taskWithCategory = createTask(ANOTHER_CATEGORY);
        List<Task> tasks = List.of(taskWithNull, taskWithCategory);

        List<Task> result = categoryManager.filterTasksByCategory(tasks, null);

        assertThat(result).hasSize(1);
        assertThat(result).contains(taskWithNull);
    }

    @Test
    void filterTasksByCategoryEmptyStringCategoryShouldMatchTasksWithEmptyCategory() {
        Task emptyCategoryTask = createTask(EMPTY_CATEGORY);
        Task normalTask = createTask(ANOTHER_CATEGORY);
        List<Task> tasks = List.of(emptyCategoryTask, normalTask);

        List<Task> result = categoryManager.filterTasksByCategory(tasks, EMPTY_CATEGORY);

        assertThat(result).hasSize(1);
        assertThat(result).contains(emptyCategoryTask);
    }

    @Test
    void filterTasksByCategoryWhenOriginalListNotModified() {
        Task task1 = createTask(TEST_CATEGORY);
        Task task2 = createTask(ANOTHER_CATEGORY);
        List<Task> originalTasks = new ArrayList<>(List.of(task1, task2));

        categoryManager.filterTasksByCategory(originalTasks, TEST_CATEGORY);

        assertThat(originalTasks).hasSize(2);
    }

    private Task createTask(String category) {
        return Task.builder().category(category).build();
    }
}
