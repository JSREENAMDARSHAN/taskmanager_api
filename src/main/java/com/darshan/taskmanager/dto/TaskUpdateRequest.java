package com.darshan.taskmanager.dto;

import com.darshan.taskmanager.entity.TaskPriority;
import com.darshan.taskmanager.entity.TaskStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record TaskUpdateRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 100)
        String title,

        @Size(max = 1000)
        String description,

        @NotNull(message = "Status is required")
        TaskStatus status,

        @NotNull(message = "Priority is required")
        TaskPriority priority,

        LocalDateTime dueDate,

        Long assignedToId
) {
}