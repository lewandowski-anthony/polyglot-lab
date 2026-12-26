package org.anthony.taskmanager.domain.task.model;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.anthony.taskmanager.domain.task.enumeration.TaskPriority;
import org.apache.commons.lang3.StringUtils;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    private Long id;
    private String title;
    private String description;
    private Boolean completed = false;
    private TaskPriority priority = TaskPriority.MEDIUM;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Task updateFrom(Task updatedTask) {
        if (updatedTask == null) {
            throw new IllegalArgumentException("Updated task cannot be null");
        }

        this.title = StringUtils.isNotBlank(updatedTask.getTitle())
            ? updatedTask.getTitle()
            : this.title;

        this.description = updatedTask.getDescription() != null
            ? updatedTask.getDescription()
            : this.description;

        this.completed = updatedTask.getCompleted() != null
            ? updatedTask.getCompleted()
            : this.completed;

        this.priority = updatedTask.getPriority() != null
            ? updatedTask.getPriority()
            : this.priority;

        this.updatedAt = LocalDateTime.now();

        return this;
    }
}
