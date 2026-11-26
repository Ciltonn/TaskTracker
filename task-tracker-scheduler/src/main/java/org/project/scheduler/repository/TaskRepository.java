package org.project.scheduler.repository;

import org.project.scheduler.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long > {
    List<Task> findTaskByUserId(Long userId);

}
