package org.anthony.taskmanager.application.rest.controllers.implementation;

import lombok.RequiredArgsConstructor;
import org.anthony.taskmanager.application.rest.controllers.TaskController;
import org.anthony.taskmanager.application.rest.dto.PageDto;
import org.anthony.taskmanager.application.rest.dto.task.ResponseTaskDto;
import org.anthony.taskmanager.application.rest.dto.task.UpsertTaskDto;
import org.anthony.taskmanager.application.rest.mapper.PageDtoMapper;
import org.anthony.taskmanager.application.rest.mapper.TaskDtoMapper;
import org.anthony.taskmanager.domain.common.exception.NotFoundException;
import org.anthony.taskmanager.domain.common.model.DomainPage;
import org.anthony.taskmanager.domain.common.model.DomainPageable;
import org.anthony.taskmanager.domain.task.model.Task;
import org.anthony.taskmanager.domain.task.port.TaskReaderPort;
import org.anthony.taskmanager.domain.task.port.TaskWriterPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TaskControllerImplementation implements TaskController {

    private final TaskReaderPort readerPort;
    private final TaskWriterPort writerPort;
    private final TaskDtoMapper taskDtoMapper;
    private final PageDtoMapper pageDtoMapper;

    @Override
    public ResponseTaskDto getTaskById(Long id) {
        return readerPort
            .findTaskById(id)
            .map(taskDtoMapper::toDto)
            .orElseThrow(() -> new NotFoundException("Task with id %s not found".formatted(id)));
    }

    @Override
    public PageDto<ResponseTaskDto> getTasks(int page, int size) {
        DomainPage<Task> tasks = readerPort.findAllTask(
            new DomainPageable(page, size)
        );

        return pageDtoMapper.toDto(tasks, taskDtoMapper::toDto);
    }

    @Override
    public ResponseTaskDto createTask(UpsertTaskDto taskDto) {
        return taskDtoMapper.toDto(writerPort.createTask(taskDtoMapper.toDomain(taskDto)));
    }

    @Override
    public ResponseTaskDto updateTask(Long id, UpsertTaskDto taskDto) {
        return taskDtoMapper.toDto(writerPort.updateTaskById(id, taskDtoMapper.toDomain(taskDto)));
    }

    @Override
    public ResponseTaskDto completeTask(Long id) {
        return null;
    }

    @Override
    public void deleteTask(Long id) {
        writerPort.deleteTaskById(id);
    }
}
