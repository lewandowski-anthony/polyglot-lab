package org.anthony.taskmanager.application.rest.dto.task.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class TaskDtoValidatorTest {

    @Test
    void shouldPassValidationWhenTitleAndPriorityAreValid() {
        assertThatCode(() -> TaskDtoValidator.validate("Write tests", "HIGH"))
            .doesNotThrowAnyException();
        assertThatCode(() -> TaskDtoValidator.validate("Write tests", null))
            .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowExceptionWhenTitleIsBlankOrNull() {
        assertThatThrownBy(() -> TaskDtoValidator.validate(null, "LOW"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TaskDtoValidator.validate("  ", "LOW"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenTitleExceedsMaxLength() {
        String tooLong = "a".repeat(256);

        assertThatThrownBy(() -> TaskDtoValidator.validate(tooLong, "MEDIUM"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenPriorityIsInvalid() {
        assertThatThrownBy(() -> TaskDtoValidator.validate("Valid", "URGENT"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldDefaultCompletedToFalseWhenNull() {
        assertThat(TaskDtoValidator.defaultCompleted(null)).isFalse();
        assertThat(TaskDtoValidator.defaultCompleted(Boolean.TRUE)).isTrue();
    }
}
