package org.anthony.taskmanager.persistence.task.mapper;

import org.anthony.taskmanager.domain.task.model.Task;
import org.anthony.taskmanager.persistence.task.entity.TaskEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TaskEntityMapper {

    Task toModel(TaskEntity taskEntity);
    TaskEntity toEntity(Task task);
}
