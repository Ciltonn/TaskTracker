package org.project.backend.tasks.controller;

import org.project.backend.dto.TaskDto;
import org.project.backend.tasks.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService taskService;

    @Autowired

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<List<TaskDto>> getTasks (Authentication authentication) {
        return ResponseEntity.ok(taskService.getTaskByUserId(extractUserId(authentication)));
    }
    @PostMapping
    public ResponseEntity<TaskDto> createTask(@RequestBody TaskDto taskDto,
                                              Authentication authentication) {
       return ResponseEntity.ok(taskService.createTask(extractUserId(authentication), taskDto));
    }
    @PatchMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable("id") Long taskId,
                                              @RequestBody TaskDto taskDto,
                                              Authentication authentication){
        return ResponseEntity.ok(taskService.updateTask(extractUserId(authentication), taskId, taskDto));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable("id") Long taskId,
                                           Authentication authentication) {
        taskService.deleteTask(extractUserId(authentication), taskId);
        return ResponseEntity.noContent().build();
    }
    private Long extractUserId (Authentication authentication) {
        return (Long) authentication.getCredentials();
    }
}
