package org.anthony.taskmanager.persistence.task.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.anthony.taskmanager.domain.common.exception.NotFoundException;
import org.anthony.taskmanager.domain.task.enumeration.TaskPriority;
import org.anthony.taskmanager.domain.task.model.Task;
import org.anthony.taskmanager.persistence.task.entity.TaskEntity;
import org.anthony.taskmanager.persistence.task.mapper.TaskEntityMapper;
import org.anthony.taskmanager.persistence.task.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
    class TaskWriterAdapterTest {

        @Mock
        private TaskRepository taskRepository;

        @Spy
        private TaskEntityMapper taskEntityMapper = Mappers.getMapper(TaskEntityMapper.class);

        @InjectMocks
        private TaskWriterAdapter adapter;

        @Test
        void shouldCreateTaskAndReturnMappedDomainModel() {
            Task input = Task.builder()
                .title("New task")
                .completed(false)
                .priority(TaskPriority.MEDIUM)
                .build();
            TaskEntity saved = TaskEntity.builder()
                .id(10L)
                .title("New task")
                .completed(false)
                .priority(TaskPriority.MEDIUM)
                .build();
            when(taskRepository.save(any(TaskEntity.class))).thenReturn(saved);

            Task result = adapter.createTask(input);

            assertThat(result.getId()).isEqualTo(10L);
            assertThat(result.getTitle()).isEqualTo("New task");
        }

        @Test
        void shouldThrowNotFoundExceptionWhenUpdatingMissingTask() {
            when(taskRepository.findById(42L)).thenReturn(Optional.empty());
            Task patch = Task.builder().title("Updated").build();

            assertThatThrownBy(() -> adapter.updateTaskById(42L, patch))
                .isInstanceOf(NotFoundException.class);
            verify(taskRepository, never()).save(any());
        }

        @Test
        void shouldDeleteTaskWhenExists() {
            when(taskRepository.existsById(5L)).thenReturn(true);

            adapter.deleteTaskById(5L);

            verify(taskRepository).deleteById(5L);
        }

        @Test
        void shouldThrowNotFoundExceptionWhenDeletingMissingTask() {
            when(taskRepository.existsById(5L)).thenReturn(false);

            assertThatThrownBy(() -> adapter.deleteTaskById(5L))
                .isInstanceOf(NotFoundException.class);
            verify(taskRepository, never()).deleteById(any());
        }
    }
