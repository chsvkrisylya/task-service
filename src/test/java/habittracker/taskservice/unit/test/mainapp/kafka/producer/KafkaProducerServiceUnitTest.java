package habittracker.taskservice.unit.test.mainapp.kafka.producer;

import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import habittracker.taskservice.mainapp.kafka.producer.KafkaProducerService;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KafkaProducerServiceUnitTest {
    @Mock
    private KafkaTemplate<String, TaskMessage> kafkaTemplate;

    @InjectMocks
    private KafkaProducerService kafkaProducerService;

    @Test
    void sendTaskMessageShouldSendMessageToKafka() {
        TaskMessage taskMessage = new TaskMessage("1", "Test Task", "IN_PROGRESS");
        String topic = "pomodoro";

        SendResult<String, TaskMessage> mockSendResult = mock(SendResult.class);
        RecordMetadata mockMetadata = mock(RecordMetadata.class);
        when(mockSendResult.getRecordMetadata()).thenReturn(mockMetadata);
        when(mockMetadata.offset()).thenReturn(10L);

        CompletableFuture<SendResult<String, TaskMessage>> mockFuture =
                CompletableFuture.completedFuture(mockSendResult);
        when(kafkaTemplate.send(topic, taskMessage)).thenReturn(mockFuture);

        kafkaProducerService.sendTaskMessage(topic, taskMessage);

        verify(kafkaTemplate).send(topic, taskMessage);
    }

}
