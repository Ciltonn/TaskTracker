package org.project.backend.tasks.service;

import org.project.backend.dto.TaskRequestDto;
import org.project.backend.dto.TaskResponseDto;
import org.project.backend.exception.NotFoundException;
import org.project.backend.tasks.model.Status;
import org.project.backend.tasks.model.Task;
import org.project.backend.tasks.repository.TaskRepository;
import org.project.backend.users.model.User;
import org.project.backend.users.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserService userService;

    @Autowired
    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDto> getTaskByUserId(Long userId) {
        return taskRepository.findAllByUserId(userId).stream()
                .map(this::toDto)
                .toList();
    }
    @Transactional
    public TaskResponseDto createTask(Long userId, TaskRequestDto taskRequestDto) {
        User user = userService.findById(userId);
        Task task = new Task(taskRequestDto.getTitle(), taskRequestDto.getDescription(), Status.TODO, user);
        return toDto(taskRepository.save(task));
    }
    @Transactional
    public TaskResponseDto updateTask(Long userId, Long taskId, TaskRequestDto taskRequestDto) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(()->new NotFoundException("Task not found"));
        if(taskRequestDto.getTitle()!=null) {
            task.setTitle(taskRequestDto.getTitle());
        }
        if(taskRequestDto.getDescription()!=null) {
            task.setDescription(taskRequestDto.getDescription());
        }
        if(taskRequestDto.getStatus()!=null) {
            task.setStatus(taskRequestDto.getStatus());
        }
        return toDto(taskRepository.save(task));

    }
    @Transactional
    public void deleteTask(Long userId, Long taskId) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(()->new NotFoundException("Task not found"));
        taskRepository.delete(task);
    }
    private TaskResponseDto toDto(Task task) {
        return new TaskResponseDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCompletedAt());
    }
}
