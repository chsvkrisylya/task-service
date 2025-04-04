package habittracker.taskservice.unit.test.mainapp;

import habittracker.taskservice.actuator.entity.MainInfo;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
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

        assertThat(mainInfo2)
                .withFailMessage("Равны")
                .isEqualTo(mainInfo1);
        assertThat(mainInfo2.hashCode())
                .withFailMessage("И по хэшу")
                .hasSameHashCodeAs(mainInfo1.hashCode());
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

        assertThat(mainInfo2)
                .withFailMessage("Не равны")
                .isNotEqualTo(mainInfo1);
        assertThat(mainInfo2.hashCode())
                .withFailMessage("И по хэшу")
                .isNotEqualTo(mainInfo1.hashCode());
    }

    @Test
    void equalsNullTest() {
        MainInfo mainInfo1 = new MainInfo();

        assertThat(mainInfo1)
                .withFailMessage("Не равен нуллу")
                .isNotNull();
    }

    @Test
    void equalsDifferentClass() {
        MainInfo mainInfo1 = new MainInfo();
        String mainInfo2 = "1";

        assertThat(mainInfo2)
                .withFailMessage("Не равны с другими классами")
                .isNotEqualTo(mainInfo1);
    }
}
