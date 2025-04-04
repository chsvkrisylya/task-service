package habittracker.taskservice.unit.test.service;

import habittracker.taskservice.mainapp.exception.TaskNotFoundException;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.repository.TaskRepository;
import habittracker.taskservice.mainapp.service.TaskServiceImpl;
import habittracker.taskservice.unit.test.testutils.TestDataProviderUnitTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doNothing;

@SpringBootTest(classes = TaskServiceImpl.class)
class TaskServiceImplUnitTest {

    @Autowired
    private TaskServiceImpl taskService;

    @MockBean
    private TaskRepository taskRepository;

    private static Task task1;
    private static Task task2;

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @BeforeAll
    static void setUp() {
        task1 = TestDataProviderUnitTest.getTask1();
        task2 = TestDataProviderUnitTest.getTask2();
    }

    @Test
    void getAllTasksTest() {

        List<Task> expectedTasks = new ArrayList<>(List.of(task1, task2));
        when(taskRepository.findAll()).thenReturn(expectedTasks);
        List<Task> actualTasks = taskService.getAllTasks();
        assertThat(actualTasks).isEqualTo(expectedTasks);
        assertThat(actualTasks, containsInAnyOrder(task1, task2));
        verify(taskRepository).findAll();

    }

    @Test
    void getTaskByIdSuccessTest() {
        Task expectedTask = task1;
        when(taskRepository.findById(1)).thenReturn(Optional.ofNullable(expectedTask));
        Task actualTask = taskService.getTaskById(1);
        assertThat(task1.getId()).isEqualTo(1);
        assertThat(expectedTask).isEqualTo(actualTask);
        verify(taskRepository).findById(1);
    }

    @Test
    void getTaskByNameSuccessTest() {
        Task expectedTask = task1;
        when(taskRepository.findTaskByName("testName1")).thenReturn(Optional.ofNullable(expectedTask));
        Task actualTask = taskService.getTaskByName("testName1");
        assertThat(task1.getName()).isEqualTo("testName1");
        assertThat(expectedTask).isEqualTo(actualTask);
        verify(taskRepository).findTaskByName("testName1");
    }

    @Test
    void updateTaskSuccessTest() {
        Task oldTask = task1;
        Task newTask = task2;
        Task expectedTask = task2;
        task2.setId(oldTask.getId());
        when(taskRepository.existsById(1)).thenReturn(true);
        when(taskRepository.save(task2)).thenReturn(expectedTask);
        Task actualTask = taskService.updateTask(1, newTask);
        assertThat(actualTask).isEqualTo(expectedTask);
        verify(taskRepository).existsById(1);
        verify(taskRepository).save(task2);
    }

    @Test
    void getTaskByIdFailTest() {
        when(taskRepository.findById(3)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> taskService.getTaskById(3))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task with id = 3 not found");
    }

    @Test
    void getTaskByNameFailTest() {
        when(taskRepository.findTaskByName("name")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> taskService.getTaskByName("name"))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task with name = name not found");
    }

    @Test
    void updateTaskFailTest() {
        when(taskRepository.existsById(3)).thenReturn(false);
        assertThatThrownBy(() -> taskService.updateTask(3, task1))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void deleteTaskFailTest() {
        when(taskRepository.existsById(3)).thenReturn(false);
        assertThatThrownBy(() -> taskService.deleteTaskById(3))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void saveNewTaskSuccessTest() {
        Task newTask = TestDataProviderUnitTest.getTask1(); // или создайте новый Task вручную
        when(taskRepository.save(newTask)).thenReturn(newTask);
        Task savedTask = taskService.saveTask(newTask);
        assertThat(savedTask).isEqualTo(newTask);
        verify(taskRepository).save(newTask);
    }

    @Test
    void deleteTaskSuccessTest() {
        int taskId = task1.getId(); // или укажите конкретный id
        when(taskRepository.existsById(taskId)).thenReturn(true);
        taskService.deleteTaskById(taskId);
        verify(taskRepository).existsById(taskId);
        verify(taskRepository).deleteById(taskId);
    }

    @Test
    void deleteTaskByIdSuccessTest() {
        int existingTaskId = 1;
        when(taskRepository.existsById(existingTaskId)).thenReturn(true);
        doNothing().when(taskRepository).deleteById(existingTaskId);
        taskService.deleteTaskById(existingTaskId);
        verify(taskRepository).existsById(existingTaskId);
        verify(taskRepository).deleteById(existingTaskId);
    }

    @Test
    void getAllTasksWhenNoTasksExistTest() {
        when(taskRepository.findAll()).thenReturn(Collections.emptyList());
        List<Task> tasks = taskService.getAllTasks();
        assertThat(tasks).isEmpty();
        verify(taskRepository).findAll();
    }

}
