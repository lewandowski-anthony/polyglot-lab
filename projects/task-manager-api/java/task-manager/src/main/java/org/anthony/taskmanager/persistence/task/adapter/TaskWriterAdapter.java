package org.anthony.taskmanager.persistence.task.adapter;

import lombok.RequiredArgsConstructor;
import org.anthony.taskmanager.domain.common.exception.NotFoundException;
import org.anthony.taskmanager.domain.task.model.Task;
import org.anthony.taskmanager.domain.task.port.TaskWriterPort;
import org.anthony.taskmanager.persistence.task.mapper.TaskEntityMapper;
import org.anthony.taskmanager.persistence.task.repository.TaskRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TaskWriterAdapter implements TaskWriterPort {

    private final TaskEntityMapper taskEntityMapper;
    private final TaskRepository taskRepository;

    @Override
    public Task createTask(Task task) {
        return taskEntityMapper.toModel(taskRepository.save(taskEntityMapper.toEntity(task)));
    }

    @Override
    public Task updateTaskById(Long id, Task task) {
        Task existingTask = taskRepository.findById(id).map(taskEntityMapper::toModel).orElseThrow(() -> new NotFoundException("Cannot update task with id : %s".formatted(id)));
        return taskEntityMapper.toModel(taskRepository.save(taskEntityMapper.toEntity(existingTask.updateFrom(task))));
    }

    @Override
    public void deleteTaskById(Long id) {
        if(!taskRepository.existsById(id)) {
            throw new NotFoundException("Cannot delete a task with id %s".formatted(id));
        }
        taskRepository.deleteById(id);
    }
}
