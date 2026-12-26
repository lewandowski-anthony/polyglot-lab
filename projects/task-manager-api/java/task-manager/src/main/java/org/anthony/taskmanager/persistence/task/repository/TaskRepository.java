package org.anthony.taskmanager.persistence.task.repository;

import org.anthony.taskmanager.persistence.task.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

}
