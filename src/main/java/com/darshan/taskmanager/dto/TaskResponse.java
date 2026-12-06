package com.darshan.taskmanager.dto;

import com.darshan.taskmanager.entity.TaskPriority;
import com.darshan.taskmanager.entity.TaskStatus;

import java.io.Serializable;
import java.time.LocalDateTime;

public record TaskResponse(

        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDateTime dueDate,

        Long createdById,
        String createdByName,

        Long assignedToId,
        String assignedToName,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) implements Serializable {
}