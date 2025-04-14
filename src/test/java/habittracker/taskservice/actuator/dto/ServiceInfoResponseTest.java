package habittracker.taskservice.actuator.dto;

import habittracker.taskservice.actuator.entity.MainInfo;
import habittracker.taskservice.actuator.entity.Metrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ServiceInfoResponseTest {

    private ServiceInfoResponse serviceInfoResponse;
    private MainInfo mainInfo;
    private Metrics metrics;

    @BeforeEach
    void setUp() {
        mainInfo = new MainInfo();
        metrics = new Metrics();
        serviceInfoResponse = new ServiceInfoResponse(mainInfo, metrics);
    }

    @Test
    void testConstructor() {
        assertThat(serviceInfoResponse).isNotNull();
        assertThat(serviceInfoResponse.getMainInfo()).isEqualTo(mainInfo);
        assertThat(serviceInfoResponse.getMetrics()).isEqualTo(metrics);
    }

    @Test
    void getMainInfo() {
        assertThat(serviceInfoResponse.getMainInfo()).isEqualTo(mainInfo);
    }

    @Test
    void setMainInfo() {
        MainInfo newMainInfo = new MainInfo();
        serviceInfoResponse.setMainInfo(newMainInfo);
        assertThat(serviceInfoResponse.getMainInfo()).isEqualTo(newMainInfo);
    }

    @Test
    void getMetrics() {
        assertThat(serviceInfoResponse.getMetrics()).isEqualTo(metrics);
    }

    @Test
    void setMetrics() {
        Metrics newMetrics = new Metrics();
        serviceInfoResponse.setMetrics(newMetrics);
        assertThat(serviceInfoResponse.getMetrics()).isEqualTo(newMetrics);
    }

    @Test
    void testNoArgsConstructor() {
        ServiceInfoResponse noArgsConstructorResponse = new ServiceInfoResponse();
        assertThat(noArgsConstructorResponse).isNotNull();
        assertThat(noArgsConstructorResponse.getMainInfo()).isNull();
        assertThat(noArgsConstructorResponse.getMetrics()).isNull();
    }

    @Test
    void testToString() {
        String expectedToString = "ServiceInfoResponse(mainInfo=" + mainInfo + ", metrics=" + metrics + ")";
        assertThat(serviceInfoResponse.toString()).isEqualTo(expectedToString);
    }
}