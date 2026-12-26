package org.anthony.taskmanager.domain.task.port;

import java.util.Optional;
import org.anthony.taskmanager.domain.common.model.DomainPage;
import org.anthony.taskmanager.domain.common.model.DomainPageable;
import org.anthony.taskmanager.domain.task.model.Task;

public interface TaskReaderPort {

    Optional<Task> findTaskById(Long id);
    DomainPage<Task> findAllTask(DomainPageable domainPageable);
}
