package habittracker.taskservice.unit.test.dtoconverter;

import habittracker.taskservice.mainapp.dto.TaskDTO;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.unit.test.testutils.TestDataProviderUnitTest;
import habittracker.taskservice.mainapp.utils.DTOtoTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class DTOtoTaskConverterUnitTest {

    private Task task;
    private TaskDTO taskDTO;

    @BeforeEach
    void setUp() {
        taskDTO = TestDataProviderUnitTest.getDTO();
        task = new Task();
        task.setName("testName1");
        task.setDescription("testDescription1");
        task.setStatus(Status.READY);
        task.setWorkDuration(20);
        task.setBreakDurationFirst(5);
        task.setBreakDurationSecond(10);
        task.setNCycles(2);
        task.setUserId(1L);
    }

    @Test
    void testDTOtoTaskConversion() {
        Task expectedTask = task;
        Task actualTask = DTOtoTask.convert(taskDTO);
        expectedTask.setStartDate(actualTask.getStartDate());
        assertThat(expectedTask).isEqualTo(actualTask);
    }
}
