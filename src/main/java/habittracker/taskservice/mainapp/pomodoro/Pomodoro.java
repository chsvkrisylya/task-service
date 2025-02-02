package habittracker.taskservice.mainapp.pomodoro;

import lombok.Data;
import lombok.Getter;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.Objects;

import static org.quartz.JobBuilder.newJob;
import static org.quartz.SimpleScheduleBuilder.simpleSchedule;
import static org.quartz.TriggerBuilder.newTrigger;

/**
 * Класс Pomodoro реализует логику техники помидора и управление таймером через Quartz Scheduler.
 * Он принимает время работы и время перерыва (в секундах), а также количество циклов работы.
 * Предоставляет методы для создания Job и Trigger для использования с Quartz Scheduler.
 */
@Data
public class Pomodoro implements Serializable {

    @Getter
    private long count = 0;
    private int cycleCount = 0;
    private int workDuration = 25;
    private int breakDuration = 5;
    private final int nCycles;
    @Getter
    private Stage stage = Stage.WORK;

    private final String name;
    private final JobDataMap dataMap = new JobDataMap();
    private long startTime;
    private boolean isRunning;
    private transient Logger logger = LoggerFactory.getLogger(Pomodoro.class.getName());

    public Pomodoro(String name, int workDuration, int breakDuration, int nCycles) {
        this.name = name;
        this.workDuration = workDuration;
        this.breakDuration = breakDuration;
        this.nCycles = nCycles;
        this.dataMap.put("pomodata", this);
    }

    /**
     * Обновляет посекундный счётчик.
     * При достижении лимита для текущей стадии (работа/перерыв)
     * обнуляет счётчик и переводит стадию в следующую.
     */
    public void increase() {
        if (stage == Stage.WORK && count >= workDuration) {
            stage = Stage.BREAK;
            logger.debug("Switching to BREAK stage"); // Debug-level log for stage change
            count = 0;
            cycleCount++;
        }
        if (cycleCount >= nCycles) {
            logger.info("All cycles completed"); // Info-level log for completion
            stage = Stage.DONE;
        }
        if (cycleCount < nCycles && stage == Stage.BREAK && count >= breakDuration) {
            stage = Stage.WORK;
            logger.debug("Switching to WORK stage"); // Debug-level log for stage change
            count = 0;
        }
        logger.debug("Current count: {}", count++); // Debug-level log for count value
    }

    /**
     * Создаёт Job для Quartz Scheduler.
     *
     * @return JobDetail с данными Pomodoro.
     */
    public JobDetail getJob() {
        return newJob(PomodoroJob.class)
                .withIdentity(name)
                .usingJobData(dataMap)
                .build();
    }

    /**
     * Создаёт Trigger для Quartz Scheduler.
     *
     * @return Trigger с расписанием для Pomodoro.
     */
    public Trigger getTrigger() {
        return newTrigger()
                .withIdentity("trigger_" + name, "pomodoro_group")
                .startNow()
                .withSchedule(simpleSchedule()
                        .withIntervalInSeconds(1)
                        .withRepeatCount(nCycles * workDuration + (nCycles - 1) * breakDuration))
                .build();
    }

    public void startTimer() {
        if (!isRunning) {
            startTime = System.currentTimeMillis();
            isRunning = true;
        }
    }

    public void stopTimer() {
        if (isRunning) {
            isRunning = false;
        }
    }

    public void resetTimer() {
        startTime = 0;
        isRunning = false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Pomodoro pomodoro = (Pomodoro) o;
        return workDuration == pomodoro.workDuration && breakDuration == pomodoro
                .breakDuration && nCycles == pomodoro.nCycles && Objects.equals(name, pomodoro.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, workDuration, breakDuration, nCycles);
    }
}
