package org.anthony.taskmanager.persistence.task.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.anthony.taskmanager.domain.common.model.DomainPage;
import org.anthony.taskmanager.domain.common.model.DomainPageable;
import org.anthony.taskmanager.domain.task.enumeration.TaskPriority;
import org.anthony.taskmanager.domain.task.model.Task;
import org.anthony.taskmanager.persistence.common.mapper.PageMapper;
import org.anthony.taskmanager.persistence.common.mapper.PageableMapper;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
    class TaskReaderAdapterTest {

        @Mock
        private TaskRepository taskRepository;

        @Spy
        private TaskEntityMapper entityMapper = Mappers.getMapper(TaskEntityMapper.class);

        @Spy
        private PageMapper pageMapper = new PageMapper();

        @Spy
        private PageableMapper pageableMapper = Mappers.getMapper(PageableMapper.class);

        @InjectMocks
        private TaskReaderAdapter adapter;

        @Test
        void shouldReturnMappedTaskWhenFoundById() {
            TaskEntity entity = TaskEntity.builder()
                .id(1L)
                .title("Read docs")
                .completed(false)
                .priority(TaskPriority.MEDIUM)
                .build();
            when(taskRepository.findById(1L)).thenReturn(Optional.of(entity));

            Optional<Task> result = adapter.findTaskById(1L);

            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(1L);
            assertThat(result.get().getTitle()).isEqualTo("Read docs");
        }

        @Test
        void shouldReturnEmptyWhenTaskNotFoundById() {
            when(taskRepository.findById(99L)).thenReturn(Optional.empty());

            assertThat(adapter.findTaskById(99L)).isEmpty();
        }

        @Test
        void shouldReturnMappedDomainPageWhenListingTasks() {
            TaskEntity entity = TaskEntity.builder()
                .id(1L)
                .title("Task")
                .completed(false)
                .priority(TaskPriority.LOW)
                .build();
            PageRequest expectedRequest = PageRequest.of(0, 5);
            when(taskRepository.findAll(expectedRequest))
                .thenReturn(new PageImpl<>(List.of(entity), expectedRequest, 1L));

            DomainPage<Task> result = adapter.findAllTask(new DomainPageable(0, 5));

            assertThat(result.content()).hasSize(1);
            assertThat(result.totalElements()).isEqualTo(1L);
            verify(taskRepository).findAll(expectedRequest);
        }
    }
