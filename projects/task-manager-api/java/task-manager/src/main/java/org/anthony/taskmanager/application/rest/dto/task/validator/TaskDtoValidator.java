package org.anthony.taskmanager.application.rest.dto.task.validator;

import java.util.Set;

public final class TaskDtoValidator {

    private static final Set<String> VALID_PRIORITIES =
        Set.of("LOW", "MEDIUM", "HIGH");

    private TaskDtoValidator() {
    }

    public static void validate(String title, String priority) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }

        if (title.length() > 255) {
            throw new IllegalArgumentException("Task title cannot exceed 255 characters");
        }

        if (priority != null && !VALID_PRIORITIES.contains(priority)) {
            throw new IllegalArgumentException("Priority must be LOW, MEDIUM or HIGH");
        }
    }

    public static Boolean defaultCompleted(Boolean completed) {
        return completed != null ? completed : false;
    }
}
