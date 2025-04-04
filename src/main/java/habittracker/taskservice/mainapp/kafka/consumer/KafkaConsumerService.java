package habittracker.taskservice.mainapp.kafka.consumer;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaConsumerService.class);

    @KafkaListener(topics = "taskTopic", groupId = "task-service-group")
    public void consume(TaskMessage taskMessage, Acknowledgment ack) {
        try {
            LOGGER.info("Received message: {}", taskMessage);
            ack.acknowledge();
        } catch (Exception e) {
            LOGGER.error("Error processing message: " + taskMessage, e);
        }
    }
}