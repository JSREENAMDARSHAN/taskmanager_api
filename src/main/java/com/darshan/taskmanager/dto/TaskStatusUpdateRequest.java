package com.darshan.taskmanager.dto;

import com.darshan.taskmanager.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusUpdateRequest(

        @NotNull(message = "Status is required")
        TaskStatus status
) {
}