package org.anthony.taskmanager.application.rest.dto.task;

import java.time.LocalDateTime;
import java.util.Set;
import org.anthony.taskmanager.application.rest.dto.task.validator.TaskDtoValidator;

public record ResponseTaskDto(
    String title,
    String description,
    Boolean completed,
    String priority
) {

    public ResponseTaskDto {
        TaskDtoValidator.validate(title, priority);
        completed = TaskDtoValidator.defaultCompleted(completed);
    }
}
