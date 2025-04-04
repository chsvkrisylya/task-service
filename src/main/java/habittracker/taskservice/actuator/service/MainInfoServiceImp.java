package habittracker.taskservice.actuator.service;

import habittracker.taskservice.actuator.controller.ActuatorController;
import habittracker.taskservice.actuator.entity.MainInfo;
import habittracker.taskservice.actuator.repository.MainInfoRepository;
import lombok.Setter;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Setter
@Service
public class MainInfoServiceImp implements ActuatorService<MainInfo> {

    private final MainInfoRepository mainInfoRepository;
    private final ActuatorController actuatorController;

    private Clock clock = Clock.systemDefaultZone();
    private static final Long SECONDS = 300L;

    public MainInfoServiceImp(MainInfoRepository mainInfoRepository,
                              ActuatorController actuatorController) {
        this.mainInfoRepository = mainInfoRepository;
        this.actuatorController = actuatorController;
    }

    public void setClock(Clock clock) {
        this.clock = clock;
    }

    @Override
    @Scheduled(fixedRateString = "10_000")
    public void saveInfo() {
        if (!Objects.isNull(actuatorController.getServiceInfo().getMainInfo())) {
            mainInfoRepository.save(actuatorController.getServiceInfo().getMainInfo());
        }
    }

    @Override
    public List<MainInfo> getInfo(Long seconds) {
        if (seconds == null) {
            throw new IllegalArgumentException("Seconds cannot be null");
        }
        if (seconds < 0) {
            throw new IllegalArgumentException("Seconds cannot be negative");
        }
        LocalDateTime timestamp = LocalDateTime.now(clock).minusSeconds(seconds);
        return mainInfoRepository.findAllWithCreatedAtBefore(timestamp);
    }

    @Override
    @Scheduled(initialDelayString = "10_000",
            fixedRateString = "10_000")
    public void deleteInfo() {
        List<MainInfo> mainInfoList = getInfo(SECONDS);
        mainInfoRepository.deleteAll(mainInfoList);
    }
}
