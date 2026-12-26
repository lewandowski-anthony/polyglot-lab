package org.anthony.taskmanager.application.rest.dto.task;

import java.time.LocalDateTime;
import org.anthony.taskmanager.application.rest.dto.task.validator.TaskDtoValidator;

public record UpsertTaskDto(
    Long id,
    String title,
    String description,
    Boolean completed,
    String priority,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {

    public UpsertTaskDto {
        TaskDtoValidator.validate(title, priority);
        completed = TaskDtoValidator.defaultCompleted(completed);
    }
}
