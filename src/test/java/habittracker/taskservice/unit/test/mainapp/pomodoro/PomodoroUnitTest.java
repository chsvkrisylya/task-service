package habittracker.taskservice.unit.test.mainapp.pomodoro;

import habittracker.taskservice.mainapp.pomodoro.Pomodoro;
import habittracker.taskservice.mainapp.pomodoro.PomodoroJob;
import habittracker.taskservice.mainapp.pomodoro.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.quartz.JobDetail;
import org.quartz.SimpleTrigger;
import org.quartz.Trigger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PomodoroUnitTest {
    private Pomodoro pomodoro;

    @BeforeEach
    void setUp() {
        pomodoro = new Pomodoro("Test", 5, 3,
                5, 5, 2, 4);
    }

    @Test
    void increaseSwitchToBreakTest() {
        for (int i = 0; i < 5; i++) {
            pomodoro.increase();
            assertThat(pomodoro.getCount())
                    .withFailMessage("Count должен увеличиваться на 1")
                    .isEqualTo(i + 1);
            assertThat(pomodoro.getStage())
                    .withFailMessage("Должно быть Stage.WORK, пока рабочее время")
                    .isEqualTo(Stage.WORK);

        }

        pomodoro.increase();
        assertThat(pomodoro.getCount())
                .withFailMessage("Count обнулился")
                .isEqualTo(1);
        assertThat(pomodoro.getStage())
                .withFailMessage("Время перекура")
                .isEqualTo(Stage.FIRST_BREAK);
    }

    @Test
    void increaseSwitchToDoneTest() {
        Pomodoro pomodoroDone = new Pomodoro("Test", 1, 1, 0, 1, 3, 2);
        for (int i = 0; i <= 10; i++) {
            pomodoroDone.increase();
        }
        assertThat(pomodoroDone.getStage()).withFailMessage("Работа сделана").isEqualTo(Stage.DONE);
    }

    @Test
    void increaseSwitchToWorkAfterBreakTest() {
        for (int i = 0; i < 5; i++) {
            pomodoro.increase();
        }
        for (int i = 0; i < 3; i++) {
            pomodoro.increase();
            assertThat(pomodoro.getStage())
                    .withFailMessage("Время перекура")
                    .isEqualTo(Stage.FIRST_BREAK);
        }
        pomodoro.increase();
        assertThat(pomodoro.getStage())
                .withFailMessage("Перекур окончен")
                .isEqualTo(Stage.WORK);

    }

    @Test
    void increaseSwitchToWorkAfterDoubleBreakTest() {
        for (int i = 0; i < 5; i++) {
            pomodoro.increase();
        }

        for (int i = 0; i < 3; i++) {
            pomodoro.increase();
            assertThat(pomodoro.getStage())
                    .withFailMessage("Время перекура")
                    .isEqualTo(Stage.FIRST_BREAK);
        }

        pomodoro.setTwoPartBreak(true); // флаг включающий двойной перекур

        for (int i = 0; i < 2; i++) {
            pomodoro.increase();
            assertThat(pomodoro.getStage())
                    .withFailMessage("Время перекура")
                    .isEqualTo(Stage.SECOND_BREAK);
        }

        pomodoro.increase();
        assertThat(pomodoro.getStage())
                .withFailMessage("Перекур окончен")
                .isEqualTo(Stage.WORK);
    }

    @Test
    void getJobReturnJobDetailTest() {
        JobDetail jobDetail = pomodoro.getJob();

        assertThat(jobDetail)
                .withFailMessage("JobDetail should not be null")
                .isNotNull();

        assertThat(jobDetail.getJobClass())
                .withFailMessage("Job class should be PomodoroJob.class")
                .isEqualTo(PomodoroJob.class);

        assertThat(jobDetail.getKey().getName())
                .withFailMessage("Job name should match")
                .isEqualTo(pomodoro.getName());

        assertThat(jobDetail.getJobDataMap())
                .withFailMessage("JobDataMap should be match")
                .isEqualTo(pomodoro.getDataMap());

    }

    @Test
    void getJobShouldThrowExceptionIfNameIsNull() {
        Pomodoro pomodoroNullName = new Pomodoro(null, 5, 3, 5, 4, 2, 4);

        assertThatThrownBy(pomodoroNullName::getJob)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Name cannot be null.");
    }

    @Test
    void getTriggerTest() {
        Trigger trigger = pomodoro.getTrigger();

        assertThat(trigger)
                .withFailMessage("Trigger should not be null")
                .isNotNull();

        assertThat(trigger.getKey().getName())
                .withFailMessage("Trigger name should match")
                .isEqualTo("trigger_" + pomodoro.getName());

        assertThat(trigger.getKey().getGroup())
                .withFailMessage("Trigger group should match")
                .isEqualTo("pomodoro_group");

        assertThat(trigger)
                .withFailMessage("Trigger should be an instance of SimpleTrigger")
                .isInstanceOf(SimpleTrigger.class);

        SimpleTrigger simpleTrigger = (SimpleTrigger) trigger;

        assertThat(simpleTrigger.getRepeatInterval())
                .withFailMessage("Repeat interval should be 1 second (1000 ms)")
                .isEqualTo(1000L);

        assertThat(simpleTrigger.getRepeatCount())
                .withFailMessage("Repeat count should match the calculated value")
                .isEqualTo((pomodoro.getNCycles() * pomodoro.getWorkDuration()
                        + (pomodoro.getNCycles() - 1) * pomodoro.getBreakDurationFirst()));
    }

    @Test
    void startTimerIfNotRunningTest() {
        pomodoro.startTimer();

        assertThat(pomodoro.isRunning())
                .withFailMessage("isRunning() should be true after startTimer()")
                .isTrue();
        assertThat(pomodoro.getStartTime() > 0)
                .withFailMessage("Start time should be set")
                .isTrue();
    }

    @Test
    void startTimerIfAlreadyRunningTest() {
        pomodoro.startTimer();
        long firstStartTime = pomodoro.getStartTime();

        pomodoro.startTimer();
        long secondStartTime = pomodoro.getStartTime();

        assertThat(pomodoro.isRunning())
                .withFailMessage("isRunning() should be true")
                .isTrue();
        assertThat(secondStartTime)
                .withFailMessage("Start time should not change when timer is already running")
                .isEqualTo(firstStartTime);

    }

    @Test
    void stopTimerIfRunningTest() {
        pomodoro.setRunning(true);

        pomodoro.stopTimer();

        assertThat(pomodoro.isRunning())
                .withFailMessage("isRunning() should be false after stopTimer()")
                .isFalse();
    }

    @Test
    void stopTimerIfNotRunningTest() {
        pomodoro.stopTimer();

        assertThat(pomodoro.isRunning())
                .withFailMessage("isRunning() should be false after stopTimer()")
                .isFalse();
    }

    @Test
    void resetTimerTest() {
        pomodoro.startTimer();

        pomodoro.resetTimer();

        assertThat(pomodoro.getStartTime())
                .withFailMessage("Start time should be zero")
                .isZero();
        assertThat(pomodoro.isRunning())
                .withFailMessage("isRunning() should be false")
                .isFalse();
    }

    @Test
    void equalsSameObjectsTest() {
        Pomodoro pomodoro2 = pomodoro;

        assertThat(pomodoro2)
                .withFailMessage("Objects should be equal")
                .isEqualTo(pomodoro);
    }

    @Test
    void equalsAndHashCodeEqualsObjectsTest() {
        Pomodoro pomodoroAnotherObjectWithSameFields =
                new Pomodoro("Test", 5, 3, 5, 5, 2, 4);

        assertThat(pomodoroAnotherObjectWithSameFields)
                .withFailMessage("Objects with the same field values should be equal")
                .isEqualTo(pomodoro);
        assertThat(pomodoroAnotherObjectWithSameFields.hashCode())
                .withFailMessage("Equal objects should have the same hash code")
                .hasSameHashCodeAs(pomodoro.hashCode());
    }

    @Test
    void equalsDifferentObjectsTest() {
        Pomodoro pomodoroDifferent = new Pomodoro("Different", 5, 3, 4, 5, 2, 4);

        assertThat(pomodoroDifferent)
                .withFailMessage("Objects with different field values should be equal")
                .isNotEqualTo(pomodoro);
    }

    @Test
    void equalsNullTest() {
        assertThat(pomodoro)
                .withFailMessage("Object should not be equal to null")
                .isNotNull();

    }

    @Test
    void equalsDifferentClassTest() {
        String differentObject = "Pomodoro";

        assertThat(differentObject)
                .withFailMessage("Object should not be equal to an instance of a different class")
                .isNotEqualTo(pomodoro);
    }

    @Test
    void getCycleCountTest() {
        assertThat(pomodoro.getCycleCount()).isZero();
    }

    @Test
    void getChillDurationTest() {
        assertThat(pomodoro.getChillDuration()).isEqualTo(5);
    }

    @Test
    void getNumOfCyclesForChillPeriodTest() {
        assertThat(pomodoro.getNumOfCyclesForChillPeriod()).isEqualTo(4);
    }

    @Test
    void getCountOfChillPeriodTest() {
        assertThat(pomodoro.getCountOfChillPeriod()).isZero();
    }

    @Test
    void getLoggerTest() {
        assertThat(pomodoro.getLogger()).isNotNull();
    }

    @Test
    void setCountTest() {
        pomodoro.setCount(10);
        assertThat(pomodoro.getCount()).isEqualTo(10);
    }

    @Test
    void setCycleCountTest() {
        pomodoro.setCycleCount(10);
        assertThat(pomodoro.getCycleCount()).isEqualTo(10);
    }

    @Test
    void setWorkDurationTest() {
        pomodoro.setWorkDuration(25);
        assertThat(pomodoro.getWorkDuration()).isEqualTo(25);
    }

    @Test
    void setChillDurationTest() {
        int newChillDuration = 10;
        pomodoro.setChillDuration(newChillDuration);
        assertThat(pomodoro.getChillDuration())
                .as("Chill duration should be updated to the new value")
                .isEqualTo(newChillDuration);
    }

    @Test
    void setNumOfCyclesForChillPeriodTest() {
        int newNumOfCycles = 6;
        pomodoro.setNumOfCyclesForChillPeriod(newNumOfCycles);
        assertThat(pomodoro.getNumOfCyclesForChillPeriod())
                .as("Number of cycles for chill period should be updated to the new value")
                .isEqualTo(newNumOfCycles);
    }

    @Test
    void setCountOfChillPeriodTest() {
        int newCountOfChillPeriod = 3;
        pomodoro.setCountOfChillPeriod(newCountOfChillPeriod);
        assertThat(pomodoro.getCountOfChillPeriod())
                .as("Count of chill period should be updated to the new value")
                .isEqualTo(newCountOfChillPeriod);
    }

    @Test
    void setStartTimeTest() {
        long newStartTime = 123456789L;
        pomodoro.setStartTime(newStartTime);
        assertThat(pomodoro.getStartTime())
                .as("Start time should be updated to the new value")
                .isEqualTo(newStartTime);
    }

    @Test
    void setLoggerTest() {
        Logger newLogger = LoggerFactory.getLogger("CustomLogger");
        pomodoro.setLogger(newLogger);
        assertThat(pomodoro.getLogger())
                .as("Logger should be updated to the new instance")
                .isEqualTo(newLogger);
    }

    @Test
    void setBreakDurationSecondUpdatesValue() {
        Pomodoro pomodoro = new Pomodoro("Test", 5, 3, 5, 5, 2, 4);
        pomodoro.setBreakDurationSecond(7);
        assertThat(pomodoro.getBreakDurationSecond()).isEqualTo(7);
    }

    @Test
    void getTriggerWhenNumOfCyclesForChillPeriodIsZeroReturnsCorrectRepeatCount() {
        Pomodoro pomodoro = new Pomodoro("NoChill", 5, 3, 0, 0, 2, 0);
        Trigger trigger = pomodoro.getTrigger();
        SimpleTrigger simpleTrigger = (SimpleTrigger) trigger;
        int expectedRepeatCount = 2 * 5 + (2 - 1) * 3;
        assertThat(simpleTrigger.getRepeatCount()).isEqualTo(expectedRepeatCount);
    }

    @Test
    void getTriggerWhenChillDurationIsZeroReturnsCorrectRepeatCount() {
        Pomodoro pomodoro = new Pomodoro("ChillZero", 5, 3, 0, 0, 2, 4);
        Trigger trigger = pomodoro.getTrigger();
        SimpleTrigger simpleTrigger = (SimpleTrigger) trigger;
        int expectedRepeatCount = 2 * 5 + (2 - 1) * 3;
        assertThat(simpleTrigger.getRepeatCount()).isEqualTo(expectedRepeatCount);
    }

    @Test
    void increaseSwitchesToSecondBreakWhenTwoPartBreakEnabled() {
        Pomodoro pomodoro = new Pomodoro("Test Pomodoro", 5, 3, 5, 10, 4, 2);
        pomodoro.setTwoPartBreak(true);

        for (int i = 0; i < 5; i++) {
            pomodoro.increase(); }
        for (int i = 0; i < 3; i++) {
            pomodoro.increase();
        }
        pomodoro.increase();
        assertThat(pomodoro.getStage()).isEqualTo(Stage.SECOND_BREAK);
    }
}