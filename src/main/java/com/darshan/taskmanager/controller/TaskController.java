package com.darshan.taskmanager.controller;

import com.darshan.taskmanager.dto.*;
import com.darshan.taskmanager.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.darshan.taskmanager.entity.TaskPriority;
import com.darshan.taskmanager.entity.TaskStatus;

import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskCreateRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(request));
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks() {

        return ResponseEntity.ok(taskService.getAllTasks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @PathVariable Long id) {

        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @GetMapping("/created-by/{userId}")
    public ResponseEntity<List<TaskResponse>> getTasksCreatedByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                taskService.getTasksCreatedByUser(userId)
        );
    }

    @GetMapping("/assigned-to/{userId}")
    public ResponseEntity<List<TaskResponse>> getTasksAssignedToUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                taskService.getTasksAssignedToUser(userId)
        );
    }

    @GetMapping("/search")
public ResponseEntity<Page<TaskResponse>> searchTasks(

        @RequestParam(defaultValue = "0") int page,

        @RequestParam(defaultValue = "10") int size,

        @RequestParam(defaultValue = "createdAt") String sortBy,

        @RequestParam(defaultValue = "DESC") String direction,

        @RequestParam(required = false) TaskStatus status,

        @RequestParam(required = false) TaskPriority priority,

        @RequestParam(required = false) Long createdById,

        @RequestParam(required = false) Long assignedToId,

        @RequestParam(required = false) String keyword) {

    return ResponseEntity.ok(
            taskService.searchTasks(
                    page,
                    size,
                    sortBy,
                    direction,
                    status,
                    priority,
                    createdById,
                    assignedToId,
                    keyword
            )
    );
}

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request) {

        return ResponseEntity.ok(
                taskService.updateTask(id, request)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long id,
            @Valid @RequestBody TaskStatusUpdateRequest request) {

        return ResponseEntity.ok(
                taskService.updateTaskStatus(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id) {

        taskService.deleteTask(id);

        return ResponseEntity.noContent().build();
    }
}