package habittracker.taskservice.mainapp.kafka.producer;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaProducerService.class);
    private final KafkaTemplate<String, TaskMessage> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, TaskMessage> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendTaskMessage(String topic, TaskMessage taskMessage) {
        LOGGER.info("Отправка сообщения в топик: {}", topic);
        CompletableFuture<SendResult<String, TaskMessage>> future =
                kafkaTemplate.send(topic, taskMessage);

        future.whenComplete((result, exception) -> {
            if (exception != null) {
                LOGGER.error("Ошибка отправки сообщения в топик: {}", topic, exception);
            } else {
                LOGGER.info("Сообщение успешно отправлено в топик: {} с офсетом: {}",
                        topic, result.getRecordMetadata().offset());
            }
        });
    }
}
