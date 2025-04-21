package habittracker.taskservice.actuator.controller;

import habittracker.taskservice.actuator.dto.ServiceInfoResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/actuator")
public class ActuatorController {

    private final RestTemplate restTemplate;
    private String actuatorUrl;

    @Value("${TASK_SERVICE_ACTUATOR_PORT}")
    private String actuatorPort;

    @Autowired
    public ActuatorController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @PostConstruct
    public void init() {
        actuatorUrl = "http://localhost:" + actuatorPort + "/actuator/info";
    }

    @GetMapping("/info")
    public ServiceInfoResponse getServiceInfo() {
        ResponseEntity<ServiceInfoResponse> response =
                restTemplate.getForEntity(actuatorUrl, ServiceInfoResponse.class);

        ServiceInfoResponse serviceInfoResponse = response.getBody();
        if (serviceInfoResponse == null) {
            throw new IllegalStateException("Service info response is null");
        }

        if (serviceInfoResponse.getMetrics() == null) {
            throw new IllegalStateException("Metrics are null");
        }

        String uptime = serviceInfoResponse.getMetrics().getUptime();
        try {
            double uptimeInSeconds = Double.parseDouble(uptime);
            double uptimeInMinutes = uptimeInSeconds / 60;
            String formattedUptime = String.format("%.2f minutes", uptimeInMinutes);
            serviceInfoResponse.getMetrics().setUptime(formattedUptime);
        } catch (NumberFormatException e) {
            serviceInfoResponse.getMetrics().setUptime("Invalid uptime format");
        }
        return serviceInfoResponse;
    }
}
