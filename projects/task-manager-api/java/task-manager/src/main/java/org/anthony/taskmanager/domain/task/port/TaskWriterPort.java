package org.anthony.taskmanager.domain.task.port;

import org.anthony.taskmanager.domain.task.model.Task;

public interface TaskWriterPort {

    Task createTask(Task task);
    Task updateTaskById(Long id, Task task);
    void deleteTaskById(Long id);

}
