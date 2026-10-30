package org.project.backend.tasks.repository;

import org.project.backend.tasks.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    Optional<Task> findAllByUserId (Long userId);
    Optional<Task> findTaskByUserIdAndTaskId(Long userId, Long taskId);
}
