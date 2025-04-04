package habittracker.taskservice.unit.test.actuator.controller;

import habittracker.taskservice.actuator.controller.ActuatorController;
import habittracker.taskservice.actuator.dto.ServiceInfoResponse;
import habittracker.taskservice.actuator.entity.MainInfo;
import habittracker.taskservice.actuator.entity.Metrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.ThrowableAssert.catchThrowable;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActuatorControllerUnitTest {
    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ActuatorController actuatorController;

    private String actuatorUrl;
    private MainInfo mockMainInfo;
    private Metrics mockMetrics;

    @BeforeEach
    void setUp() {
        Locale.setDefault(Locale.US);
        String actuatorPort = System.getProperty("actuator.port", "8080");
        actuatorUrl = "http://localhost:" + actuatorPort + "/actuator/info";

        ReflectionTestUtils.setField(actuatorController, "actuatorPort", actuatorPort);
        actuatorController.init();

        mockMainInfo = new MainInfo();
        mockMainInfo.setApplicationName("MyService");
        mockMainInfo.setAppVersion("1.0.0");
        mockMainInfo.setActiveProfiles(List.of("dev", "test"));

        mockMetrics = new Metrics();
    }

    @Test
    void testGetServiceInfoValidResponse() {
        mockMetrics.setUptime("120.0");
        ServiceInfoResponse mockResponse = new ServiceInfoResponse(mockMainInfo, mockMetrics);

        when(restTemplate.getForEntity(actuatorUrl, ServiceInfoResponse.class))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        ServiceInfoResponse result = actuatorController.getServiceInfo();

        assertThat(result).isNotNull();
        assertThat(result.getMainInfo().getApplicationName()).isEqualTo("MyService");
        assertThat(result.getMainInfo().getAppVersion()).isEqualTo("1.0.0");
        assertThat(result.getMetrics().getUptime()).isEqualTo("2.00 minutes");
    }

    @Test
    void testGetServiceInfoNullResponse() {
        when(restTemplate.getForEntity(actuatorUrl, ServiceInfoResponse.class))
                .thenReturn(new ResponseEntity<>(null, HttpStatus.OK));

        Throwable thrown = catchThrowable(() -> actuatorController.getServiceInfo());

        assertThat(thrown)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Service info response is null");
    }

    @Test
    void testGetServiceInfoNullMetrics() {
        ServiceInfoResponse mockResponse = new ServiceInfoResponse(mockMainInfo, null);

        when(restTemplate.getForEntity(actuatorUrl, ServiceInfoResponse.class))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        Throwable thrown = catchThrowable(() -> actuatorController.getServiceInfo());

        assertThat(thrown)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Metrics are null");
    }

    @Test
    void testGetServiceInfoHttpError() {
        when(restTemplate.getForEntity(actuatorUrl, ServiceInfoResponse.class))
                .thenThrow(new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error"));

        Throwable thrown = catchThrowable(() -> actuatorController.getServiceInfo());

        assertThat(thrown)
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Internal Server Error");
        assertThat(((ResponseStatusException) thrown).getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void testGetServiceInfoInvalidUptime() {
        mockMetrics.setUptime("invalid_data");
        ServiceInfoResponse mockResponse = new ServiceInfoResponse(mockMainInfo, mockMetrics);

        when(restTemplate.getForEntity(actuatorUrl, ServiceInfoResponse.class))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        ServiceInfoResponse result = actuatorController.getServiceInfo();

        assertThat(result.getMetrics().getUptime()).isEqualTo("Invalid uptime format");
    }

    @Test
    void testGetServiceInfoTimeout() {
        when(restTemplate.getForEntity(actuatorUrl, ServiceInfoResponse.class))
                .thenThrow(new ResourceAccessException("Timeout while accessing actuator"));

        Throwable thrown = catchThrowable(() -> actuatorController.getServiceInfo());

        assertThat(thrown)
                .isInstanceOf(ResourceAccessException.class)
                .hasMessageContaining("Timeout while accessing actuator");
    }
}
