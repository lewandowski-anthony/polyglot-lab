package org.anthony.taskmanager.persistence.task.adapter;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.anthony.taskmanager.domain.common.model.DomainPage;
import org.anthony.taskmanager.domain.common.model.DomainPageable;
import org.anthony.taskmanager.domain.task.model.Task;
import org.anthony.taskmanager.domain.task.port.TaskReaderPort;
import org.anthony.taskmanager.persistence.common.mapper.PageMapper;
import org.anthony.taskmanager.persistence.common.mapper.PageableMapper;
import org.anthony.taskmanager.persistence.task.mapper.TaskEntityMapper;
import org.anthony.taskmanager.persistence.task.repository.TaskRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TaskReaderAdapter implements TaskReaderPort {

    private final TaskRepository taskRepository;
    private final TaskEntityMapper entityMapper;
    private final PageMapper pageMapper;
    private final PageableMapper pageableMapper;

    @Override
    public Optional<Task> findTaskById(Long id) {
        return taskRepository.findById(id).map(entityMapper::toModel);
    }

    @Override
    public DomainPage<Task> findAllTask(DomainPageable domainPageable) {
        Pageable pageable = pageableMapper.toPageable(domainPageable);
        return pageMapper.toDomainPage(
            taskRepository.findAll(pageable).map(entityMapper::toModel)
        );
    }
}
