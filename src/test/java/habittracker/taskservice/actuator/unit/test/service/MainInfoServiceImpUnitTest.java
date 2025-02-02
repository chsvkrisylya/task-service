package habittracker.taskservice.actuator.unit.test.service;

import habittracker.taskservice.actuator.controller.ActuatorController;
import habittracker.taskservice.actuator.dto.ServiceInfoResponse;
import habittracker.taskservice.actuator.entity.MainInfo;
import habittracker.taskservice.actuator.repository.MainInfoRepository;
import habittracker.taskservice.actuator.service.MainInfoServiceImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MainInfoServiceImpUnitTest {
    @Mock
    private MainInfoRepository mainInfoRepositoryMock;

    @Mock
    private ActuatorController actuatorControllerMock;

    private MainInfoServiceImp mainInfoServiceTest;
    private final Clock fixedClock = Clock.fixed(Instant.parse("2023-10-10T12:00:00Z"), ZoneId.systemDefault());
    private static final long SECONDS = 300L;

    @BeforeEach
    void setUp() {
        mainInfoServiceTest = new MainInfoServiceImp(mainInfoRepositoryMock, actuatorControllerMock);
        mainInfoServiceTest.setClock(fixedClock);
    }

    @Test
    void saveInfoWhenMainInfoIsNotNullShouldSaveToRepository() {
        MainInfo mainInfo = new MainInfo();
        ServiceInfoResponse serviceInfoResponse = mock(ServiceInfoResponse.class);
        when(serviceInfoResponse.getMainInfo()).thenReturn(mainInfo);
        when(actuatorControllerMock.getServiceInfo()).thenReturn(serviceInfoResponse);

        mainInfoServiceTest.saveInfo();

        verify(mainInfoRepositoryMock).save(mainInfo);
    }

    @Test
    void saveInfoWhenMainInfoIsNullShouldNotSaveToRepository() {
        ServiceInfoResponse serviceInfoResponse = mock(ServiceInfoResponse.class);
        when(serviceInfoResponse.getMainInfo()).thenReturn(null);
        when(actuatorControllerMock.getServiceInfo()).thenReturn(serviceInfoResponse);

        mainInfoServiceTest.saveInfo();

        verify(mainInfoRepositoryMock, never()).save(any());
    }

    @Test
    void getInfoWhenSecondsIsValidShouldReturnListOfMainInfo() {
        LocalDateTime expectedTimestamp = LocalDateTime.now(fixedClock).minusSeconds(SECONDS);

        MainInfo mainInfo1 = new MainInfo();
        MainInfo mainInfo2 = new MainInfo();
        List<MainInfo> expectedMainInfoList = Arrays.asList(mainInfo1, mainInfo2);

        when(mainInfoRepositoryMock.findAllWithCreatedAtBefore(expectedTimestamp))
                .thenReturn(expectedMainInfoList);

        List<MainInfo> result = mainInfoServiceTest.getInfo(SECONDS);

        assertEquals(expectedMainInfoList, result);
        verify(mainInfoRepositoryMock).findAllWithCreatedAtBefore(expectedTimestamp);
    }

    @Test
    void getInfoWhenSecondsIsNullShouldThrowException() {
        Long invalidSeconds = null;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                mainInfoServiceTest.getInfo(invalidSeconds));

        assertEquals("Seconds cannot be null", exception.getMessage());
        verify(mainInfoRepositoryMock, never()).findAllWithCreatedAtBefore(any());
    }

    @Test
    void getInfoWhenSecondsIsNegativeShouldThrowException() {
        Long invalidSeconds = -SECONDS;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                mainInfoServiceTest.getInfo(invalidSeconds));

        assertEquals("Seconds cannot be negative", exception.getMessage());
        verify(mainInfoRepositoryMock, never()).findAllWithCreatedAtBefore(any());
    }

    @Test
    void getInfoWhenNoDataFoundShouldReturnEmptyList() {
        LocalDateTime expectedTimestamp = LocalDateTime.now(fixedClock).minusSeconds(SECONDS);

        when(mainInfoRepositoryMock.findAllWithCreatedAtBefore(expectedTimestamp))
                .thenReturn(Collections.emptyList());

        List<MainInfo> result = mainInfoServiceTest.getInfo(SECONDS);

        assertEquals(Collections.emptyList(), result);
        verify(mainInfoRepositoryMock).findAllWithCreatedAtBefore(expectedTimestamp);
    }

    @Test
    void deleteInfoWhenRecordsExistShouldCallDeleteAll() {
        MainInfoServiceImp spyService = Mockito.spy(mainInfoServiceTest);

        MainInfo info1 = new MainInfo();
        MainInfo info2 = new MainInfo();
        List<MainInfo> mockData = Arrays.asList(info1, info2);

        doReturn(mockData).when(spyService).getInfo(SECONDS);

        spyService.deleteInfo();

        verify(spyService).getInfo(SECONDS);
        verify(mainInfoRepositoryMock).deleteAll(mockData);
    }

    @Test
    void deleteInfoWhenNoRecordsShouldNotCallDelete() {
        MainInfoServiceImp spyService = Mockito.spy(mainInfoServiceTest);

        doReturn(Collections.emptyList()).when(spyService).getInfo(SECONDS);

        spyService.deleteInfo();

        verify(spyService).getInfo(SECONDS);
        verify(mainInfoRepositoryMock).deleteAll(Collections.emptyList());
    }
}