package com.darshan.taskmanager.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@ConditionalOnProperty(
    prefix = "app.kafka",
    name = "enabled",
    havingValue = "true"
)
public class TaskEventPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(TaskEventPublisher.class);

    private final KafkaTemplate<Object, Object> kafkaTemplate;
    private final String topic;

    public TaskEventPublisher(
            KafkaTemplate<Object, Object> kafkaTemplate,
            @Value("${app.kafka.task-topic}") String topic) {

        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishTaskEvent(TaskEvent event) {

        kafkaTemplate.send(
                topic,
                String.valueOf(event.taskId()),
                event
        ).whenComplete((result, exception) -> {

            if (exception != null) {
                log.error(
                        "Failed to publish task event: {}",
                        event.eventId(),
                        exception
                );
            } else {
                log.info(
                        "Task event published successfully: {}",
                        event.eventType()
                );
            }
        });
    }
}