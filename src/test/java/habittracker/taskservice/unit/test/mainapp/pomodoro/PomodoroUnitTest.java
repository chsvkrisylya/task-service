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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PomodoroUnitTest {
    private Pomodoro pomodoro;
    
    @BeforeEach
    void setUp() {
        pomodoro = new Pomodoro("Test", 5, 3, 2);
    }
    
    @Test
    void increaseSwitchToBreakTest() {
        for (int i = 0; i < 5; i++) {
            pomodoro.increase();
            assertEquals(i + 1, pomodoro.getCount(), "Count должен увеличиваться на 1");
            assertEquals(Stage.WORK, pomodoro.getStage(), "Должно быть Stage.WORK, пока рабочее время");
        }

        pomodoro.increase();
        assertEquals(1, pomodoro.getCount(), "Count обнулился");
        assertEquals(Stage.BREAK, pomodoro.getStage(), "Время перекура");
    }

    @Test
    void increaseSwitchToDoneTest() {
        Pomodoro pomodoroDone = new Pomodoro("Test", 2, 2, 1);
        for (int i = 0; i < 4; i++) {
            pomodoroDone.increase();
        }
        assertEquals(Stage.DONE, pomodoroDone.getStage(), "Работа сделана");
    }

    @Test
    void increaseSwitchToWorkAfterBreakTest() {
        for (int i = 0; i < 5; i++) {
            pomodoro.increase();
        }
        for (int i = 0; i < 3; i++) {
            pomodoro.increase();
            assertEquals(Stage.BREAK, pomodoro.getStage(), "Время перекура");
        }
        pomodoro.increase();
        assertEquals(Stage.WORK, pomodoro.getStage(), "Перекур окончен");
    }
    
    @Test
    void getJobReturnJobDetailTest() {
        JobDetail jobDetail = pomodoro.getJob();

        assertNotNull(jobDetail, "JobDetail should not be null");
        assertEquals(PomodoroJob.class, jobDetail.getJobClass(), "Job class should be PomodoroJob.class");
        assertEquals(pomodoro.getName(), jobDetail.getKey().getName(), "Job name should match");
        assertEquals(pomodoro.getDataMap(), jobDetail.getJobDataMap(), "JobDataMap should be match");
    }

    @Test
    void getJobShouldThrowExceptionIfNameIsNull() {
        Pomodoro pomodoroNullName = new Pomodoro(null, 5, 3, 2);
        
        assertThrows(IllegalArgumentException.class, pomodoroNullName::getJob, "Name should be null");
    }
    
    @Test
    void getTriggerTest() {
        Trigger trigger = pomodoro.getTrigger();
        
        assertNotNull(trigger, "Trigger should not be null");
        assertEquals("trigger_" + pomodoro.getName(), trigger.getKey().getName(),
                "Trigger name should match");
        assertEquals("pomodoro_group", trigger.getKey().getGroup(), "Trigger group should match");
        assertInstanceOf(SimpleTrigger.class, trigger, "Trigger should be an instance of SimpleTrigger");
        
        SimpleTrigger simpleTrigger = (SimpleTrigger) trigger;
        assertEquals(1000L, simpleTrigger.getRepeatInterval(),
                "Repeat interval should be 1 second (1000 ms)");
        assertEquals((pomodoro.getNCycles() * pomodoro.getWorkDuration()
                      + (pomodoro.getNCycles() - 1) * pomodoro.getBreakDuration()), simpleTrigger.getRepeatCount(),
                "Repeat count should match the calculated value");
    }
    
    @Test
    void startTimerIfNotRunningTest() {
        pomodoro.startTimer();
        
        assertTrue(pomodoro.isRunning(), "isRunning() should be true after startTimer()");
        assertTrue(pomodoro.getStartTime() > 0, "Start time should be set");
    }
    
    @Test
    void startTimerIfAlreadyRunningTest() {
        pomodoro.startTimer();
        long firstStartTime = pomodoro.getStartTime();
        
        pomodoro.startTimer();
        long secondStartTime = pomodoro.getStartTime();
        
        assertTrue(pomodoro.isRunning(), "isRunning() should be true");
        assertEquals(firstStartTime, secondStartTime,
                "Start time should not change when timer is already running");
    }
    
    @Test
    void stopTimerIfRunningTest() {
        pomodoro.setRunning(true);
        
        pomodoro.stopTimer();
        
        assertFalse(pomodoro.isRunning(), "isRunning() should be false after stopTimer()");
    }
    
    @Test
    void stopTimerIfNotRunningTest() {
        pomodoro.stopTimer();
        
        assertFalse(pomodoro.isRunning(), "isRunning() should be false after stopTimer()");
    }
    
    @Test
    void resetTimerTest() {
        pomodoro.startTimer();
        
        pomodoro.resetTimer();
        
        assertEquals(0, pomodoro.getStartTime(), "Start time should be zero");
        assertFalse(pomodoro.isRunning(), "isRunning() should be false");
    }
    
    @Test
    void equalsSameObjectsTest() {
        assertEquals(pomodoro, pomodoro, "Objects should be equal");
    }
    
    @Test
    void equalsAndHashCodeEqualsObjectsTest() {
        Pomodoro pomodoroAnotherObjectWithSameFields =
                new Pomodoro("Test", 5, 3, 2);
        
        assertEquals(pomodoro, pomodoroAnotherObjectWithSameFields,
                "Objects with the same field values should be equal");
        assertEquals(pomodoro.hashCode(), pomodoroAnotherObjectWithSameFields.hashCode(),
                "Equal objects should have the same hash code");
    }
    
    @Test
    void equalsDifferentObjectsTest() {
        Pomodoro pomodoroDifferent = new Pomodoro("Different", 5, 3, 2);
        
        assertNotEquals(pomodoro, pomodoroDifferent,
                "Objects with different field values should not be equal");
    }
    
    @Test
    void equalsNullTest() {
        assertNotEquals(null, pomodoro, "Object should not be equal to null");
    }
    
    @Test
    void equalsDifferentClassTest() {
        String differentObject = "Pomodoro";
        
        assertNotEquals(pomodoro, differentObject,
                "Object should not be equal to an instance of a different class");
    }
}
