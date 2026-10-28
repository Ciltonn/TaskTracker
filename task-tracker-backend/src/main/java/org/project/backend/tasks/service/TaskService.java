package org.project.backend.tasks.service;

import org.project.backend.dto.TaskDto;
import org.project.backend.tasks.model.Task;
import org.project.backend.tasks.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional
    public List<TaskDto> getTaskByUserId(Long userId) {
        return taskRepository.findAllByUserId(userId).stream()
                .map(task -> new TaskDto(task.getTitle(), task.getDescription(), task.getStatus()))
                .toList();
    }
}
