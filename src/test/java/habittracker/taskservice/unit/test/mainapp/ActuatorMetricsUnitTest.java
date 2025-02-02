package habittracker.taskservice.unit.test.mainapp;

import habittracker.taskservice.actuator.entity.Metrics;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
class ActuatorMetricsUnitTest {

    @Test
    void equalsAndHashCodeSameObjectsTest() {
        LocalDateTime now = LocalDateTime.now();
        Metrics metrics1 = new Metrics();
        Metrics metrics2 = new Metrics();
        metrics1.setId(1L);
        metrics2.setId(1L);
        metrics1.setBuildVersion("1");
        metrics2.setBuildVersion("1");
        metrics1.setCpuUsage("CpuUsage");
        metrics2.setCpuUsage("CpuUsage");
        metrics1.setMemoryUsage("MemoryUsage");
        metrics2.setMemoryUsage("MemoryUsage");
        metrics1.setCreatedAt(now);
        metrics2.setCreatedAt(now);
        metrics1.setUptime("Uptime");
        metrics2.setUptime("Uptime");
        metrics1.setBuildVersion("BuildVersion");
        metrics2.setBuildVersion("BuildVersion");
        metrics1.setLastCommit("LastCommit");
        metrics2.setLastCommit("LastCommit");

        assertEquals(metrics1, metrics2, "Объекты должны быть равны");
        assertEquals(metrics1.hashCode(), metrics2.hashCode(), "И по хэшкоду");
    }

    @Test
    void equalsAndHashCodeDifferentObjectsTest() {
        Metrics metrics1 = new Metrics();
        Metrics metrics2 = new Metrics();
        metrics1.setId(1L);
        metrics2.setId(2L);
        metrics1.setBuildVersion("1");
        metrics2.setBuildVersion("2");
        metrics1.setCpuUsage("CpuUsage");
        metrics2.setCpuUsage("CpuUsage2");
        metrics1.setMemoryUsage("MemoryUsage");
        metrics2.setMemoryUsage("MemoryUsage2");
        metrics1.setCreatedAt(LocalDateTime.now());
        metrics2.setCreatedAt(LocalDateTime.now());
        metrics1.setUptime("Uptime");
        metrics2.setUptime("Uptime2");
        metrics1.setBuildVersion("BuildVersion");
        metrics2.setBuildVersion("BuildVersion2");
        metrics1.setLastCommit("LastCommit");
        metrics2.setLastCommit("LastCommit2");

        assertNotEquals(metrics1, metrics2, "Не равны");
        assertNotEquals(metrics1.hashCode(), metrics2.hashCode(), "И по хэшкоду не равны");
    }

    @Test
    void equalsNullTest() {
        Metrics metrics1 = new Metrics();
        metrics1.setId(1L);
        metrics1.setBuildVersion("1");
        metrics1.setCpuUsage("CpuUsage");
        metrics1.setMemoryUsage("MemoryUsage");
        metrics1.setCreatedAt(LocalDateTime.now());
        metrics1.setUptime("Uptime");
        metrics1.setLastCommit("LastCommit");
        metrics1.setBuildVersion("BuildVersion");

        assertNotEquals(null, metrics1, "Не равен нуллу");
    }

    @Test
    void equalsDifferentClass() {
        Metrics metrics1 = new Metrics();
        String metrics2 = "metrics2";

        assertNotEquals(metrics1, metrics2, "Не равен с другим классом");
    }
}
