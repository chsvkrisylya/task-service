package habittracker.taskservice.unit.test.mainapp;

import habittracker.taskservice.mainapp.dto.TaskDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TaskDTOUnitTest {
    @Test
    void taskDTOBuilderCreatesCorrectObject() {
        TaskDTO taskDTO = TaskDTO.builder()
                .name("Test Task")
                .description("Test Description")
                .workDuration(25)
                .breakDurationFirst(5)
                .breakDurationSecond(10)
                .chillDuration(15)
                .nCycles(4)
                .numOfCyclesForChillPeriod(2)
                .userId(1L)
                .pomodoroCount(3)
                .build();

        assertThat(taskDTO.getName()).isEqualTo("Test Task");
        assertThat(taskDTO.getDescription()).isEqualTo("Test Description");
        assertThat(taskDTO.getWorkDuration()).isEqualTo(25);
        assertThat(taskDTO.getBreakDurationFirst()).isEqualTo(5);
        assertThat(taskDTO.getBreakDurationSecond()).isEqualTo(10);
        assertThat(taskDTO.getChillDuration()).isEqualTo(15);
        assertThat(taskDTO.getNCycles()).isEqualTo(4);
        assertThat(taskDTO.getNumOfCyclesForChillPeriod()).isEqualTo(2);
        assertThat(taskDTO.getUserId()).isEqualTo(1L);
        assertThat(taskDTO.getPomodoroCount()).isEqualTo(3);
    }
}
