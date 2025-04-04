package habittracker.taskservice.mainapp.utils;

import habittracker.taskservice.mainapp.dto.TaskDTO;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;

import java.time.LocalDateTime;

public class DTOtoTask {

    private DTOtoTask() {
    }

    public static Task convert(TaskDTO taskDTO) {
        Task task = new Task();
        task.setName(taskDTO.getName());
        task.setDescription(taskDTO.getDescription());
        task.setStatus(Status.READY);
        task.setWorkDuration(taskDTO.getWorkDuration());
        task.setBreakDurationFirst(taskDTO.getBreakDurationFirst());
        task.setBreakDurationSecond(taskDTO.getBreakDurationSecond());
        task.setChillDuration(taskDTO.getChillDuration());
        task.setNCycles(taskDTO.getNCycles());
        task.setNumOfCyclesForChillPeriod(taskDTO.getNumOfCyclesForChillPeriod());
        task.setStartDate(LocalDateTime.now());
        task.setUserId(taskDTO.getUserId());
        task.setPomodoroCount(taskDTO.getPomodoroCount());
        return task;
    }
}
