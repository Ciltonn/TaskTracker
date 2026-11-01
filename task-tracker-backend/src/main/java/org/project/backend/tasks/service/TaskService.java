package org.project.backend.tasks.service;

import org.project.backend.dto.TaskDto;
import org.project.backend.exception.NotFoundException;
import org.project.backend.tasks.model.Status;
import org.project.backend.tasks.model.Task;
import org.project.backend.tasks.repository.TaskRepository;
import org.project.backend.users.model.User;
import org.project.backend.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskDto> getTaskByUserId(Long userId) {
        return taskRepository.findAllByUserId(userId).stream()
                .map(this::toDto)
                .toList();
    }
    @Transactional
    public TaskDto createTask(Long userId, TaskDto taskDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(()->new NotFoundException("User not found"));
        Task task = new Task(taskDto.getTitle(), taskDto.getDescription(), Status.TODO, user);
        return toDto(taskRepository.save(task));
    }
    @Transactional
    public TaskDto updateTask(Long userId, Long taskId, TaskDto taskDto) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(()->new NotFoundException("Task not found"));
        if(taskDto.getTitle()!=null) {
            task.setTitle(taskDto.getTitle());
        }
        if(taskDto.getDescription()!=null) {
            task.setDescription(taskDto.getDescription());
        }
        if(taskDto.getStatus()!=null) {
            task.setStatus(taskDto.getStatus());
        }
        return toDto(taskRepository.save(task));

    }
    @Transactional
    public void deleteTask(Long userId, Long taskId) {
        Task task = taskRepository.findByIdAndUserId(userId, taskId)
                .orElseThrow(()->new NotFoundException("Task not found"));
        taskRepository.delete(task);
    }
    private TaskDto toDto(Task task) {
        return new TaskDto(task.getTitle(), task.getDescription(), task.getStatus());
    }
}
