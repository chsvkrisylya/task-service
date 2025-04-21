package habittracker.taskservice.actuator.service.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.metrics.MetricsEndpoint;
import org.springframework.boot.actuate.metrics.MetricsEndpoint.MetricDescriptor;
import org.springframework.boot.actuate.metrics.MetricsEndpoint.Sample;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.info.GitProperties;
import org.springframework.core.env.Environment;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomInfoActuatorTest {

    private Environment environment;
    private BuildProperties buildProperties;
    private MetricsEndpoint metricsEndpoint;
    private GitProperties gitProperties;
    private CustomInfoActuator customInfoActuator;

    @BeforeEach
    void setUp() {
        environment = mock(Environment.class);
        buildProperties = mock(BuildProperties.class);
        metricsEndpoint = mock(MetricsEndpoint.class);
        gitProperties = mock(GitProperties.class);

        customInfoActuator = new CustomInfoActuator(environment, buildProperties, metricsEndpoint, gitProperties);
    }

    @Test
    void contribute() {
        when(buildProperties.getName()).thenReturn("TestApp");
        when(buildProperties.getArtifact()).thenReturn("test-artifact");
        when(buildProperties.getTime()).thenReturn(Instant.parse("2023-01-01T00:00:00Z"));
        when(buildProperties.getVersion()).thenReturn("??????");

        when(environment.getProperty("server.servlet.context-path", "/")).thenReturn("/api");
        when(environment.getActiveProfiles()).thenReturn(new String[]{"dev", "test"});

        // Настройка метрик
        Sample uptimeSample = mock(Sample.class);
        when(uptimeSample.getValue()).thenReturn(12345.67);

        Sample cpuUsageSample = mock(Sample.class);
        when(cpuUsageSample.getValue()).thenReturn(0.75);

        Sample memoryUsageSample = mock(Sample.class);
        when(memoryUsageSample.getValue()).thenReturn(512.0);

        // Мокирование MetricDescriptor для каждой метрики
        MetricDescriptor uptimeResponse = mock(MetricDescriptor.class);
        when(uptimeResponse.getMeasurements()).thenReturn(Collections.singletonList(uptimeSample));
        when(metricsEndpoint.metric(eq("process.uptime"), isNull())).thenReturn(uptimeResponse);

        MetricDescriptor cpuUsageResponse = mock(MetricDescriptor.class);
        when(cpuUsageResponse.getMeasurements()).thenReturn(Collections.singletonList(cpuUsageSample));
        when(metricsEndpoint.metric(eq("process.cpu.usage"), isNull())).thenReturn(cpuUsageResponse);

        MetricDescriptor memoryUsageResponse = mock(MetricDescriptor.class);
        when(memoryUsageResponse.getMeasurements()).thenReturn(Collections.singletonList(memoryUsageSample));
        when(metricsEndpoint.metric(eq("jvm.memory.used"), isNull())).thenReturn(memoryUsageResponse);

        when(gitProperties.getBranch()).thenReturn("main");
        when(gitProperties.getCommitId()).thenReturn("abc123");

        // Создаем реальный объект Info.Builder для проверки
        Info.Builder builder = mock(Info.Builder.class);

        // Act: вызываем метод contribute (реализация интерфейса InfoContributor)
        customInfoActuator.contribute(builder);

        // Assert: проверяем, что методы были вызваны с правильными аргументами
        ArgumentCaptor<Map<String, Object>> mainInfoCaptor = ArgumentCaptor.forClass(Map.class);
        ArgumentCaptor<Map<String, Object>> metricsCaptor = ArgumentCaptor.forClass(Map.class);

        verify(builder).withDetail(eq("mainInfo"), mainInfoCaptor.capture());
        verify(builder).withDetail(eq("metrics"), metricsCaptor.capture());

        Map<String, Object> mainInfo = mainInfoCaptor.getValue();
        Map<String, Object> metrics = metricsCaptor.getValue();

        // Проверяем содержимое mainInfo
        assertThat(mainInfo)
                .containsEntry("applicationName", "TestApp")
                .containsEntry("artifactId", "test-artifact")
                .containsEntry("launchTime", Instant.parse("2023-01-01T00:00:00Z"))
                .containsEntry("appVersion", "??????")
                .containsEntry("contextPath", "/api")
                .containsEntry("activeProfiles", new String[]{"dev", "test"});

        // Проверяем содержимое metrics
        assertThat(metrics)
                .containsEntry("uptime", 12345.67)
                .containsEntry("cpuUsage", 0.75)
                .containsEntry("memoryUsage", 512.0)
                .containsEntry("buildVersion", "??????") // Заменено на фактическое значение
                .containsEntry("currentBranch", "main")
                .containsEntry("lastCommit", "abc123");
    }
}