package habittracker.taskservice.unit.test.mainapp;

import habittracker.taskservice.actuator.entity.MainInfo;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import java.time.LocalDateTime;

class ActuatorMainInfoUnitTest {

    @Test
    void equalsAndHashCodeSameObjectsTest() {
        LocalDateTime now = LocalDateTime.now();
        MainInfo mainInfo1 = new MainInfo();
        mainInfo1.setId(1);
        mainInfo1.setAppVersion("1");
        mainInfo1.setApplicationName("test");
        mainInfo1.setCreatedAt(now);
        mainInfo1.setContextPath("context");
        MainInfo mainInfo2 = new MainInfo();
        mainInfo2.setId(1);
        mainInfo2.setAppVersion("1");
        mainInfo2.setApplicationName("test");
        mainInfo2.setCreatedAt(now);
        mainInfo2.setContextPath("context");

        assertEquals(mainInfo1, mainInfo2, "Равны");
        assertEquals(mainInfo1.hashCode(), mainInfo2.hashCode(), "И по хэшу");
    }

    @Test
    void equalsAndHashCodeDifferentObjectsTest() {
        MainInfo mainInfo1 = new MainInfo();
        mainInfo1.setId(1);
        mainInfo1.setAppVersion("1");
        mainInfo1.setApplicationName("test");
        mainInfo1.setCreatedAt(LocalDateTime.now());
        mainInfo1.setContextPath("context");
        MainInfo mainInfo2 = new MainInfo();
        mainInfo2.setId(2);
        mainInfo2.setAppVersion("2");
        mainInfo2.setApplicationName("test2");
        mainInfo2.setCreatedAt(LocalDateTime.now());
        mainInfo2.setContextPath("context2");

        assertNotEquals(mainInfo1, mainInfo2, "Не равны");
        assertNotEquals(mainInfo1.hashCode(), mainInfo2.hashCode(), "И по хэшу");
    }

    @Test
    void equalsNullTest() {
        MainInfo mainInfo1 = new MainInfo();

        assertNotEquals(null, mainInfo1, "Не равен нуллу");
    }

    @Test
    void equalsDifferentClass() {
        MainInfo mainInfo1 = new MainInfo();
        String mainInfo2 = "1";

        assertNotEquals(mainInfo1, mainInfo2, "Не равны с другими классами");
    }
}
