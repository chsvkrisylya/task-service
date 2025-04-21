package habittracker.taskservice.actuator.service;

import habittracker.taskservice.actuator.controller.ActuatorController;
import habittracker.taskservice.actuator.dto.ServiceInfoResponse;
import habittracker.taskservice.actuator.entity.Metrics;
import habittracker.taskservice.actuator.repository.MetricsRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MetricsServiceImpUnitTest {
    @Mock
    private MetricsRepository metricsRepositoryMock;

    @Mock
    private ActuatorController actuatorControllerMock;

    @InjectMocks
    private MetricsServiceImp metricsServiceTest;

    private static final long SECONDS = 300L;

    private final Clock fixedClock = Clock.fixed(Instant.parse("2023-10-10T12:00:00Z"),
            ZoneId.systemDefault());

    @BeforeEach
    public void setUp() {
        metricsServiceTest.setClock(fixedClock);
    }

    @Test
    void saveInfoWhenMetricsIsNotNullShouldSaveToRepository() {

        // Arrange
        Metrics metrics = new Metrics();
        ServiceInfoResponse serviceInfoResponse = mock(ServiceInfoResponse.class);
        when(serviceInfoResponse.getMetrics()).thenReturn(metrics);
        when(actuatorControllerMock.getServiceInfo()).thenReturn(serviceInfoResponse);

        // Act
        metricsServiceTest.saveInfo();

        // Assert
        verify(metricsRepositoryMock).save(metrics);
    }

    @Test
    void saveInfoWhenMetricsIsNullShouldNotSaveToRepository() {
        ServiceInfoResponse serviceInfoResponse = mock(ServiceInfoResponse.class);
        when(serviceInfoResponse.getMetrics()).thenReturn(null);
        when(actuatorControllerMock.getServiceInfo()).thenReturn(serviceInfoResponse);

        metricsServiceTest.saveInfo();

        verify(metricsRepositoryMock, never()).save(any());
    }

    @Test
    void getInfoWhenSecondsIsValidShouldReturnListOfMetrics() {

        LocalDateTime expectedTimestamp = LocalDateTime.now(fixedClock).minusSeconds(SECONDS);

        Metrics metrics1 = new Metrics();
        Metrics metrics2 = new Metrics();
        List<Metrics> expectedMetricsList = Arrays.asList(metrics1, metrics2);

        when(metricsRepositoryMock.findAllWithCreatedAtBefore(expectedTimestamp))
                .thenReturn(expectedMetricsList);

        List<Metrics> result = metricsServiceTest.getInfo(SECONDS);

        Assertions.assertNotNull(result);

        assertThat(result)
                .withFailMessage("Список метрик должен быть одинаковым по размеру")
                .hasSize(expectedMetricsList.size());
        assertThat(result).isEqualTo(expectedMetricsList);
        verify(metricsRepositoryMock).findAllWithCreatedAtBefore(expectedTimestamp);
    }

    @Test
    void getInfoWhenSecondsIsNullShouldThrowException() {

        assertThatThrownBy(() -> metricsServiceTest.getInfo(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Seconds cannot be null");

        verify(metricsRepositoryMock, never()).findAllWithCreatedAtBefore(any());
    }

    @Test
    void getInfoWhenSecondsIsNegativeShouldThrowException() {
        Long invalidSeconds = -SECONDS;

        assertThatThrownBy(() -> metricsServiceTest.getInfo(invalidSeconds))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Seconds cannot be negative");

        verify(metricsRepositoryMock, never()).findAllWithCreatedAtBefore(any());
    }

    @Test
    void getInfoWhenNoDataFoundShouldReturnEmptyList() {
        LocalDateTime expectedTimestamp = LocalDateTime.now(fixedClock).minusSeconds(SECONDS);

        when(metricsRepositoryMock.findAllWithCreatedAtBefore(expectedTimestamp))
                .thenReturn(Collections.emptyList());

        List<Metrics> result = metricsServiceTest.getInfo(SECONDS);

        assertThat(result).isEmpty();
        verify(metricsRepositoryMock).findAllWithCreatedAtBefore(expectedTimestamp);
    }

    @Test
    void deleteInfoWhenRecordsExistShouldCallDeleteAll() {
        MetricsServiceImp spyService = Mockito.spy(metricsServiceTest);
        Metrics metrics1 = new Metrics();
        Metrics metrics2 = new Metrics();
        List<Metrics> mockData = Arrays.asList(metrics1, metrics2);

        doReturn(mockData).when(spyService).getInfo(SECONDS);

        spyService.deleteInfo();

        verify(spyService).getInfo(SECONDS);
        verify(metricsRepositoryMock).deleteAll(mockData);
    }

    @Test
    void deleteInfoWhenNoRecordsShouldNotCallDelete() {
        MetricsServiceImp spyService = Mockito.spy(metricsServiceTest);

        doReturn(Collections.emptyList()).when(spyService).getInfo(SECONDS);

        spyService.deleteInfo();

        verify(spyService).getInfo(SECONDS);
        verify(metricsRepositoryMock).deleteAll(Collections.emptyList());
    }
}





