package com.darshan.taskmanager.controller;

import com.darshan.taskmanager.dto.*;
import com.darshan.taskmanager.entity.TaskPriority;
import com.darshan.taskmanager.entity.TaskStatus;
import com.darshan.taskmanager.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // --------------------------------------------------
    // CREATE TASK
    // --------------------------------------------------

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskCreateRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(
                        request,
                        authentication.getName()
                ));
    }

    // --------------------------------------------------
    // GET ALL ACCESSIBLE TASKS
    // --------------------------------------------------

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(
            Authentication authentication) {

        return ResponseEntity.ok(
                taskService.getAllTasks(authentication.getName())
        );
    }

    // --------------------------------------------------
    // GET TASK BY ID
    // --------------------------------------------------

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                taskService.getTaskById(
                        id,
                        authentication.getName()
                )
        );
    }

    // --------------------------------------------------
    // GET TASKS CREATED BY USER
    // --------------------------------------------------

    @GetMapping("/created-by/{userId}")
    public ResponseEntity<List<TaskResponse>> getTasksCreatedByUser(
            @PathVariable Long userId,
            Authentication authentication) {

        return ResponseEntity.ok(
                taskService.getTasksCreatedByUser(
                        userId,
                        authentication.getName()
                )
        );
    }

    // --------------------------------------------------
    // GET TASKS ASSIGNED TO USER
    // --------------------------------------------------

    @GetMapping("/assigned-to/{userId}")
    public ResponseEntity<List<TaskResponse>> getTasksAssignedToUser(
            @PathVariable Long userId,
            Authentication authentication) {

        return ResponseEntity.ok(
                taskService.getTasksAssignedToUser(
                        userId,
                        authentication.getName()
                )
        );
    }

    // --------------------------------------------------
    // SEARCH TASKS
    // --------------------------------------------------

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

            @RequestParam(required = false) String keyword,

            Authentication authentication) {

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
                        keyword,
                        authentication.getName()
                )
        );
    }

    // --------------------------------------------------
    // UPDATE TASK
    // --------------------------------------------------

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                taskService.updateTask(
                        id,
                        request,
                        authentication.getName()
                )
        );
    }

    // --------------------------------------------------
    // UPDATE TASK STATUS
    // --------------------------------------------------

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long id,
            @Valid @RequestBody TaskStatusUpdateRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                taskService.updateTaskStatus(
                        id,
                        request,
                        authentication.getName()
                )
        );
    }

    // --------------------------------------------------
    // DELETE TASK
    // --------------------------------------------------

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id,
            Authentication authentication) {

        taskService.deleteTask(
                id,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}