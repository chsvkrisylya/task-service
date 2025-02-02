package habittracker.taskservice.actuator.dto;

import habittracker.taskservice.actuator.entity.MainInfo;
import habittracker.taskservice.actuator.entity.Metrics;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceInfoResponse {
    private MainInfo mainInfo;
    private Metrics metrics;
}
