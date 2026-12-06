package com.darshan.taskmanager.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Component
@ConditionalOnProperty(
    prefix = "app.kafka",
    name = "enabled",
    havingValue = "true"
)
public class TaskEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(TaskEventConsumer.class);

    @KafkaListener(
            topics = "${app.kafka.task-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeTaskEvent(TaskEvent event) {

        log.info("Received Task Event");
        log.info("Event ID: {}", event.eventId());
        log.info("Task ID: {}", event.taskId());
        log.info("Event Type: {}", event.eventType());
        log.info("Task Title: {}", event.title());

        switch (event.eventType()) {

            case "TASK_CREATED" ->
                    log.info("Notification: A new task was created.");

            case "TASK_UPDATED" ->
                    log.info("Notification: A task was updated.");

            case "TASK_COMPLETED" ->
                    log.info("Notification: A task was completed.");

            case "TASK_DELETED" ->
                    log.info("Notification: A task was deleted.");

            default ->
                    log.warn("Unknown task event: {}", event.eventType());
        }
    }
}