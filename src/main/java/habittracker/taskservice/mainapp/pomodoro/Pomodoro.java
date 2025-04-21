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
    private int workDuration; // Время работы в минутах
    private int breakDurationFirst; // Первый перерыв
    private int breakDurationSecond; // Второй перерыв (если выбран. Смотри флаг twoPartBreak)
    private boolean twoPartBreak; // Флаг: одно- или двухкомпонентный перерыв
    private int chillDuration;
    private int numOfCyclesForChillPeriod;
    private final int nCycles;

    @Getter
    private Stage stage = Stage.WORK;
    private int countOfChillPeriod = 0;
    private final String name;
    private final JobDataMap dataMap = new JobDataMap();
    private long startTime;
    private boolean isRunning;
    private transient Logger logger = LoggerFactory.getLogger(Pomodoro.class.getName());

    public Pomodoro(String name, int workDuration,
                    int breakDurationFirst, int breakDurationSecond,
                    int chillDuration, int nCycles, int numOfCyclesForChillPeriod) {
        this.name = name;
        this.workDuration = workDuration;
        this.breakDurationFirst = breakDurationFirst;
        this.breakDurationSecond = breakDurationSecond;
        this.chillDuration = chillDuration;
        this.nCycles = nCycles;
        this.numOfCyclesForChillPeriod = numOfCyclesForChillPeriod;
        this.dataMap.put("pomodata", this);
    }

    /**
     * Обновляет посекундный счётчик.
     * При достижении лимита для текущей стадии (работа/перерыв)
     * обнуляет счётчик и переводит стадию в следующую.
     */
    public void increase() {
        handleWorkStage();
        handleCompletion();
        handleBreakStages();
        logger.debug("Current count: {}", count++);
    }

    /**
     * метод для перевода стадии из рабочего процесса, в стадию первый перерыв или на отдых
     */
    private void handleWorkStage() {
        if (stage == Stage.WORK && count >= workDuration) {
            if (shouldSwitchToChill()) {
                switchToChill();
            } else {
                switchToFirstBreak();
            }
            count = 0;
            cycleCount++;
        }
    }

    /**
     * Реализация проверки перехода на стадию отдых
     */
    private boolean shouldSwitchToChill() {
        return numOfCyclesForChillPeriod != 0
                && cycleCount / numOfCyclesForChillPeriod >= 1 + countOfChillPeriod;
    }

    /**
     * метод перехода на стадию отдых
     */
    private void switchToChill() {
        stage = Stage.CHILL;
        countOfChillPeriod++;
        logger.debug("Switching to CHILL stage");
    }

    /**
     * метод перехода на стадию первый перерыв
     */
    private void switchToFirstBreak() {
        stage = Stage.FIRST_BREAK;
        logger.debug("Switching to BREAK stage");
    }

    /**
     * метод обработки перехода настадию завершено, если выполнено необходимое количество циклов
     * и стадия была в работе или отдых
     */
    private void handleCompletion() {
        if (cycleCount >= nCycles && (stage == Stage.WORK || stage == Stage.CHILL)) {
            logger.info("All cycles completed");
            stage = Stage.DONE;
        }
    }

    /**
     * метод обработки перехода на метод двух или одно компонентного перерыва
     */
    private void handleBreakStages() {
        if (cycleCount < nCycles) {
            if (twoPartBreak) {
                handleTwoPartBreak();
            } else {
                handleSinglePartBreak();
            }
        }
    }

    /**
     * метод выполняет логику двух компонентного перерыва
     */
    private void handleTwoPartBreak() {
        if (stage == Stage.FIRST_BREAK && count >= breakDurationFirst) {
            stage = Stage.SECOND_BREAK;
            logger.debug("Switching to SECOND_BREAK stage");
        } else if (stage == Stage.SECOND_BREAK && count >= breakDurationSecond) {
            stage = Stage.WORK;
            logger.debug("Switching to WORK stage");
        }
    }

    /**
     * метод выполняет логику одно компонентного перерыва
     */
    private void handleSinglePartBreak() {
        if (stage == Stage.FIRST_BREAK && count >= breakDurationFirst) {
            stage = Stage.WORK;
            logger.debug("Switching to WORK stage");
        }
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
                        .withRepeatCount(((numOfCyclesForChillPeriod == 0) || (chillDuration == 0))
                                ? nCycles * workDuration + (nCycles - 1) * breakDurationFirst : nCycles * workDuration
                                + (nCycles - 1) * breakDurationFirst
                                + nCycles / numOfCyclesForChillPeriod * (chillDuration - breakDurationFirst)))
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
        return workDuration == pomodoro.workDuration && breakDurationFirst == pomodoro
                .breakDurationFirst && nCycles == pomodoro.nCycles && Objects.equals(name, pomodoro.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, workDuration, breakDurationFirst, nCycles);
    }
}
