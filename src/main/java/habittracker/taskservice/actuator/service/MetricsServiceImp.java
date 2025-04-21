package habittracker.taskservice.actuator.service;

import habittracker.taskservice.actuator.controller.ActuatorController;
import habittracker.taskservice.actuator.entity.Metrics;
import habittracker.taskservice.actuator.repository.MetricsRepository;
import lombok.Data;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Data
@Service
public class MetricsServiceImp implements ActuatorService<Metrics> {

    private final MetricsRepository metricsRepository;
    private final ActuatorController actuatorController;
    private Clock clock = Clock.systemDefaultZone();
    private static final Long SECONDS = 300L;

    public MetricsServiceImp(MetricsRepository metricsRepository, ActuatorController actuatorController) {
        this.metricsRepository = metricsRepository;
        this.actuatorController = actuatorController;
    }

    @Override
    @Scheduled(fixedRateString = "10_000")
    public void saveInfo() {
        if (!Objects.isNull(actuatorController.getServiceInfo().getMetrics())) {
            metricsRepository.save(actuatorController.getServiceInfo().getMetrics());
        }
    }

    @Override
    public List<Metrics> getInfo(Long seconds) {
        if (seconds == null) {
            throw new IllegalArgumentException("Seconds cannot be null");
        }
        if (seconds < 0) {
            throw new IllegalArgumentException("Seconds cannot be negative");
        }
        LocalDateTime timestamp = LocalDateTime.now(clock).minusSeconds(seconds);
        return metricsRepository.findAllWithCreatedAtBefore(timestamp);
    }

    @Override
    @Scheduled(initialDelayString = "10_000",
            fixedRateString = "10_000")
    public void deleteInfo() {
        List<Metrics> metricsList = getInfo(SECONDS);
        metricsRepository.deleteAll(metricsList);
    }
}
