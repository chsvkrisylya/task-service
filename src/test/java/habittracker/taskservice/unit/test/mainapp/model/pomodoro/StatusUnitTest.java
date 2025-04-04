package habittracker.taskservice.unit.test.mainapp.model.pomodoro;

import habittracker.taskservice.mainapp.model.pomodoro.Status;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

 class StatusUnitTest {

    @Test
    void testEnumValues() {
        assertThat(Status.values()).containsExactly(
                Status.READY,
                Status.STARTED,
                Status.PAUSED,
                Status.STOPPED,
                Status.RESUMED,
                Status.COMPLETE
        );

    }

     @Test
     void testEnumOrder() {
         assertThat(Status.values()).containsExactly(
                 Status.READY,
                 Status.STARTED,
                 Status.PAUSED,
                 Status.STOPPED,
                 Status.RESUMED,
                 Status.COMPLETE
         );
     }

     @Test
     void testEnumSize() {
         assertThat(Status.values()).hasSize(6);
     }
}
