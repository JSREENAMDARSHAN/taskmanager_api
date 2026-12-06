package com.darshan.taskmanager.event;

import java.time.LocalDateTime;

public record TaskEvent(

        String eventId,

        Long taskId,

        String eventType,

        String title,

        Long createdById,

        Long assignedToId,

        LocalDateTime occurredAt

) {
}