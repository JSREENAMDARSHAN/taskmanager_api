package com.darshan.taskmanager.dto;

import com.darshan.taskmanager.entity.TaskPriority;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record TaskCreateRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 100, message = "Title cannot exceed 100 characters")
        String title,

        @Size(max = 1000, message = "Description cannot exceed 1000 characters")
        String description,

        @NotNull(message = "Priority is required")
        TaskPriority priority,

        LocalDateTime dueDate,

        @NotNull(message = "Creator user ID is required")
        Long createdById,

        Long assignedToId
) {
}