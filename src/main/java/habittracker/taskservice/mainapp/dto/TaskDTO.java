package habittracker.taskservice.mainapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskDTO {
    private String name;
    private String description;
    private int workDuration;
    private int breakDuration;
    private int nCycles;
    private Long userId;
    private int pomodoroCount;
}
