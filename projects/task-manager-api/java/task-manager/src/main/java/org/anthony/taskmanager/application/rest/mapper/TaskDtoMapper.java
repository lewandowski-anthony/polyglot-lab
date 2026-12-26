package org.anthony.taskmanager.application.rest.mapper;

import org.anthony.taskmanager.application.rest.dto.task.ResponseTaskDto;
import org.anthony.taskmanager.application.rest.dto.task.UpsertTaskDto;
import org.anthony.taskmanager.domain.task.model.Task;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TaskDtoMapper {

    ResponseTaskDto toDto(Task task);
    Task toDomain(ResponseTaskDto task);
    Task toDomain(UpsertTaskDto task);
}
