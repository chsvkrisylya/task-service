package habittracker.taskservice.unit.test.mainapp.kafka.consumer;

import habittracker.taskservice.mainapp.kafka.consumer.KafkaConsumerService;
import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.support.Acknowledgment;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

@ExtendWith(MockitoExtension.class)
class KafkaConsumerServiceUnitTest {

    @Test
    void consumeShouldLogMessage() {
        Logger mockLogger = mock(Logger.class);
        try (MockedStatic<LoggerFactory> mockedLoggerFactory = mockStatic(LoggerFactory.class)) {
            mockedLoggerFactory.when(() -> LoggerFactory.getLogger(KafkaConsumerService.class)).thenReturn(mockLogger);

            KafkaConsumerService kafkaConsumerService = new KafkaConsumerService();
            TaskMessage taskMessage = new TaskMessage("1", "Test Task", "IN_PROGRESS");

            Acknowledgment ack = mock(Acknowledgment.class);

            kafkaConsumerService.consume(taskMessage, ack);

            verify(mockLogger).info("Received message: {}", taskMessage);
        }
    }
}
