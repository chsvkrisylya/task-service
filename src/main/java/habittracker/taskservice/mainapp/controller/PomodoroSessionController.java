package habittracker.taskservice.mainapp.controller;

import habittracker.taskservice.mainapp.exception.TaskNotFoundException;
import habittracker.taskservice.mainapp.model.task.Status;
import habittracker.taskservice.mainapp.model.task.Task;
import habittracker.taskservice.mainapp.pomodoro.Pomodoro;
import habittracker.taskservice.mainapp.pomodoro.PomodoroService;
import habittracker.taskservice.mainapp.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@Tag(name = "Контроллер, осуществляющий операции запуска,"
        + " постановки на паузу, возобновление работы и остановку Pomodoro-таймера.")
@RequestMapping("/tasks/{id}/pomodoro")
public class PomodoroSessionController {

    private static final String TASK_STARTED = "Task started";
    private static final String TASK_PAUSED = "Task paused";
    private static final String TASK_RESUMED = "Task resumed";
    private static final String TASK_STOPPED = "Task stopped";
    private static final String TASK_NOT_RUNNING = "Task is already not running";
    private static final String TASK_RUNNING_CONFLICT = "Task is already running";
    private static final String TASK_NOT_PAUSED = "Task is not paused";
    private static final String STATUS_UPDATED_LOG = "Status updated successfully. Current status: {}";
    private static final String STATUS_MISMATCH_LOG = "Requested operation doesn't match the current state: {}";
    private static final String SCHEDULER_EXCEPTION = "Scheduler exception occurred";

    private final PomodoroService pomodoroService;
    private final TaskService taskService;

    @Autowired
    public PomodoroSessionController(PomodoroService pomodoroService, TaskService taskService) {
        this.pomodoroService = pomodoroService;
        this.taskService = taskService;
    }

    @Operation(
            summary = "Запуск Pomodoro-таймера",
            description = "Запускает Pomodoro-таймер с параметрами, соответствующими задаче с указанным id"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = TASK_STARTED),
            @ApiResponse(responseCode = "409", description = TASK_RUNNING_CONFLICT),
            @ApiResponse(responseCode = "500", description = SCHEDULER_EXCEPTION)
    })
    @PostMapping("/start")
    public ResponseEntity<String> run(@PathVariable int id) throws SchedulerException {
        Task task = taskService.getTaskById(id);
        Status status = task.getStatus();
        if (status == Status.READY
                || status == Status.COMPLETE
                || status == Status.STOPPED) {
            task.setStatus(Status.STARTED);
            Pomodoro timer = new Pomodoro(
                    task.getName(),
                    task.getWorkDuration(),
                    task.getBreakDurationFirst(),
                    task.getBreakDurationSecond(),
                    task.getChillDuration(),
                    task.getNCycles(),
                    task.getNumOfCyclesForChillPeriod());
            pomodoroService.schedule(timer);
            taskService.updateTask(id, task);
            log.info(STATUS_UPDATED_LOG, task.getStatus());
            return new ResponseEntity<>(TASK_STARTED, HttpStatus.OK);
        } else {
            log.warn(STATUS_MISMATCH_LOG, status);
            return new ResponseEntity<>(TASK_RUNNING_CONFLICT, HttpStatus.CONFLICT);
        }
    }

    @Operation(
            summary = "Постановка Pomodoro-таймера на паузу.",
            description = "Ставит на паузу запущенный Pomodoro-таймер, соответствующий задаче с указанным id"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = TASK_PAUSED),
            @ApiResponse(responseCode = "409", description = TASK_NOT_RUNNING),
            @ApiResponse(responseCode = "500", description = SCHEDULER_EXCEPTION)
    })
    @PostMapping("/pause")
    public ResponseEntity<String> pause(@PathVariable int id) throws SchedulerException {
        Task task = taskService.getTaskById(id);
        Status status = task.getStatus();
        if (status == Status.STARTED || status == Status.RESUMED) {
            task.setStatus(Status.PAUSED);
            pomodoroService.pause(task.getName());
            taskService.updateTask(id, task);
            log.info(STATUS_UPDATED_LOG, task.getStatus());
            return new ResponseEntity<>(TASK_PAUSED, HttpStatus.OK);
        } else {
            log.warn(STATUS_MISMATCH_LOG, status);
            return new ResponseEntity<>(TASK_NOT_RUNNING, HttpStatus.CONFLICT);
        }
    }

    @Operation(
            summary = "Возобновление работы Pomodoro-таймера",
            description = "Возобновляет работу поставленного на паузу Pomodoro-таймера,"
                    + " соответствующего задаче с указанным id"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = TASK_RESUMED),
            @ApiResponse(responseCode = "409", description = TASK_NOT_PAUSED),
            @ApiResponse(responseCode = "500", description = SCHEDULER_EXCEPTION)
    })
    @PostMapping("/resume")
    public ResponseEntity<String> resume(@PathVariable int id) throws SchedulerException {
        Task task = taskService.getTaskById(id);
        Status status = task.getStatus();
        if (status == Status.PAUSED) {
            task.setStatus(Status.RESUMED);
            pomodoroService.resume(task.getName());
            taskService.updateTask(id, task);
            log.info(STATUS_UPDATED_LOG, task.getStatus());
            return new ResponseEntity<>(TASK_RESUMED, HttpStatus.OK);
        } else {
            log.warn(STATUS_MISMATCH_LOG, status);
            return new ResponseEntity<>(TASK_NOT_PAUSED, HttpStatus.CONFLICT);
        }
    }

    @Operation(
            summary = "Остановка Pomodoro-таймера",
            description = "Окончательно остонавливает Pomodoro-таймер, соответствующий задаче с указанным id"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = TASK_STOPPED),
            @ApiResponse(responseCode = "409", description = TASK_NOT_RUNNING),
            @ApiResponse(responseCode = "500", description = SCHEDULER_EXCEPTION)
    })
    @PostMapping("/stop")
    public ResponseEntity<String> stop(@PathVariable int id) throws SchedulerException {
        Task task = taskService.getTaskById(id);
        Status status = task.getStatus();
        if (status != Status.STOPPED
                && status != Status.COMPLETE
                && status != Status.READY) {
            task.setStatus(Status.STOPPED);
            pomodoroService.stop(task.getName());
            taskService.updateTask(id, task);
            log.info(STATUS_UPDATED_LOG, task.getStatus());
            return new ResponseEntity<>(TASK_STOPPED, HttpStatus.OK);
        } else {
            log.warn(STATUS_MISMATCH_LOG, status);
            return new ResponseEntity<>(TASK_NOT_RUNNING, HttpStatus.CONFLICT);
        }
    }

    @ExceptionHandler
    private ResponseEntity<String> handleException(SchedulerException e) {
        return new ResponseEntity<>(SCHEDULER_EXCEPTION, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler
    private ResponseEntity<String> handleException(TaskNotFoundException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
    }
}
