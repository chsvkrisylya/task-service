package habittracker.taskservice.unit.test.mainapp.kafka.dto;


import habittracker.taskservice.mainapp.kafka.dto.TaskMessage;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

class TaskMessageValidationUnitTest {
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    void testValid() {
        TaskMessage taskMessage = new TaskMessage("123", "Valid Task", "IN_PROGRESS");
        Set<jakarta.validation.ConstraintViolation<TaskMessage>> violations = validator.validate(taskMessage);
        Assertions.assertTrue(violations.isEmpty());
    }

    @Test
    void testInvalid() {
        TaskMessage taskMessage = new TaskMessage(null, "", "");
        Set<ConstraintViolation<TaskMessage>> violations = validator.validate(taskMessage);
        Assertions.assertFalse(violations.isEmpty());
        Assertions.assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("taskId")));
        Assertions.assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("taskDescription")));
        Assertions.assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("status")));
    }
}
