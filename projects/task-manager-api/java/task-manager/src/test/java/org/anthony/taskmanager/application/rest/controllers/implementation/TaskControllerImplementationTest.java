package org.anthony.taskmanager.application.rest.controllers.implementation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.anthony.taskmanager.application.rest.dto.PageDto;
import org.anthony.taskmanager.application.rest.dto.task.ResponseTaskDto;
import org.anthony.taskmanager.application.rest.dto.task.UpsertTaskDto;
import org.anthony.taskmanager.application.rest.mapper.PageDtoMapper;
import org.anthony.taskmanager.application.rest.mapper.TaskDtoMapper;
import org.anthony.taskmanager.domain.common.exception.NotFoundException;
import org.anthony.taskmanager.domain.common.model.DomainPage;
import org.anthony.taskmanager.domain.common.model.DomainPageable;
import org.anthony.taskmanager.domain.task.enumeration.TaskPriority;
import org.anthony.taskmanager.domain.task.model.Task;
import org.anthony.taskmanager.domain.task.port.TaskReaderPort;
import org.anthony.taskmanager.domain.task.port.TaskWriterPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
    class TaskControllerImplementationTest {

        @Mock
        private TaskReaderPort readerPort;

        @Mock
        private TaskWriterPort writerPort;

        @Spy
        private TaskDtoMapper taskDtoMapper = Mappers.getMapper(TaskDtoMapper.class);

        @Spy
        private PageDtoMapper pageDtoMapper = new PageDtoMapper() {};

        @InjectMocks
        private TaskControllerImplementation controller;

        @Test
        void shouldReturnTaskDtoWhenTaskExists() {
            Task task = Task.builder()
                .id(1L)
                .title("Demo")
                .description("Desc")
                .completed(false)
                .priority(TaskPriority.HIGH)
                .build();
            when(readerPort.findTaskById(1L)).thenReturn(Optional.of(task));

            ResponseTaskDto dto = controller.getTaskById(1L);

            assertThat(dto.title()).isEqualTo("Demo");
            assertThat(dto.priority()).isEqualTo("HIGH");
        }

        @Test
        void shouldThrowNotFoundExceptionWhenTaskDoesNotExist() {
            when(readerPort.findTaskById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> controller.getTaskById(1L))
                .isInstanceOf(NotFoundException.class);
        }

        @Test
        void shouldReturnPagedTasksWhenListing() {
            Task task = Task.builder().id(1L).title("T1").completed(false).priority(TaskPriority.LOW).build();
            DomainPage<Task> page = new DomainPage<>(List.of(task), 0, 10, 1L, 1);
            when(readerPort.findAllTask(new DomainPageable(0, 10))).thenReturn(page);

            PageDto<ResponseTaskDto> result = controller.getTasks(0, 10);

            assertThat(result.content()).hasSize(1);
            assertThat(result.totalElements()).isEqualTo(1L);
        }

        @Test
        void shouldCreateTaskViaWriterPort() {
            UpsertTaskDto request = new UpsertTaskDto(null, "Create me", null, null, "MEDIUM", null, null);
            Task saved = Task.builder().id(5L).title("Create me").completed(false).priority(TaskPriority.MEDIUM).build();
            when(writerPort.createTask(any(Task.class))).thenReturn(saved);

            ResponseTaskDto response = controller.createTask(request);

            assertThat(response.title()).isEqualTo("Create me");
            verify(writerPort).createTask(any(Task.class));
        }

        @Test
        void shouldUpdateTaskViaWriterPort() {
            UpsertTaskDto request = new UpsertTaskDto(5L, "Updated", null, true, "HIGH", null, null);
            Task updated = Task.builder().id(5L).title("Updated").completed(true).priority(TaskPriority.HIGH).build();
            when(writerPort.updateTaskById(eq(5L), any(Task.class))).thenReturn(updated);

            ResponseTaskDto response = controller.updateTask(5L, request);

            assertThat(response.completed()).isTrue();
        }

        @Test
        void shouldDeleteTaskViaWriterPort() {
            controller.deleteTask(7L);

            verify(writerPort).deleteTaskById(7L);
        }
    }
