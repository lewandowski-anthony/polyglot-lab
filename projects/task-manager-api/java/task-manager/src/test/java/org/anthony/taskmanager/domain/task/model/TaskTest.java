package org.anthony.taskmanager.domain.task.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.anthony.taskmanager.domain.task.enumeration.TaskPriority;
import org.junit.jupiter.api.Test;

class TaskTest {

    @Test
    void shouldUpdateAllFieldsAndRefreshUpdatedAtWhenUpdateTaskIsComplete() {
        LocalDateTime initialTime = LocalDateTime.of(2025, 1, 1, 10, 0);
        Task existing = Task.builder()
            .id(1L)
            .title("Old title")
            .description("Old desc")
            .completed(false)
            .priority(TaskPriority.LOW)
            .createdAt(initialTime)
            .updatedAt(initialTime)
            .build();

        Task patch = Task.builder()
            .title("New title")
            .description("New desc")
            .completed(true)
            .priority(TaskPriority.HIGH)
            .build();

        existing.updateFrom(patch);

        assertThat(existing.getId()).isEqualTo(1L);
        assertThat(existing.getTitle()).isEqualTo("New title");
        assertThat(existing.getDescription()).isEqualTo("New desc");
        assertThat(existing.getCompleted()).isTrue();
        assertThat(existing.getPriority()).isEqualTo(TaskPriority.HIGH);
        assertThat(existing.getCreatedAt()).isEqualTo(initialTime);
        assertThat(existing.getUpdatedAt()).isAfterOrEqualTo(initialTime);
    }

    @Test
    void shouldPreserveExistingFieldsWhenPatchFieldsAreBlankOrNull() {
        Task existing = Task.builder()
            .id(2L)
            .title("Keep me")
            .description("Keep desc")
            .completed(true)
            .priority(TaskPriority.HIGH)
            .build();

        Task patch = Task.builder()
            .title("   ")
            .description(null)
            .completed(null)
            .priority(null)
            .build();

        existing.updateFrom(patch);

        assertThat(existing.getTitle()).isEqualTo("Keep me");
        assertThat(existing.getDescription()).isEqualTo("Keep desc");
        assertThat(existing.getCompleted()).isTrue();
        assertThat(existing.getPriority()).isEqualTo(TaskPriority.HIGH);
    }

    @Test
    void shouldThrowExceptionWhenUpdatedTaskIsNull() {
        Task existing = Task.builder().id(1L).title("Task").build();

        assertThatThrownBy(() -> existing.updateFrom(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("null");
    }
}
