package com.darshan.taskmanager.specification;

import com.darshan.taskmanager.entity.Task;
import com.darshan.taskmanager.entity.TaskPriority;
import com.darshan.taskmanager.entity.TaskStatus;

import org.springframework.data.jpa.domain.Specification;

public class TaskSpecification {

    private TaskSpecification() {
    }

    public static Specification<Task> hasStatus(TaskStatus status) {
        return (root, query, cb) ->
                status == null ? null :
                        cb.equal(root.get("status"), status);
    }

    public static Specification<Task> hasPriority(TaskPriority priority) {
        return (root, query, cb) ->
                priority == null ? null :
                        cb.equal(root.get("priority"), priority);
    }

    public static Specification<Task> createdBy(Long userId) {
        return (root, query, cb) ->
                userId == null ? null :
                        cb.equal(root.get("createdBy").get("id"), userId);
    }

    public static Specification<Task> assignedTo(Long userId) {
        return (root, query, cb) ->
                userId == null ? null :
                        cb.equal(root.get("assignedTo").get("id"), userId);
    }

    public static Specification<Task> titleContains(String keyword) {
        return (root, query, cb) ->
                keyword == null || keyword.isBlank() ? null :
                        cb.like(
                                cb.lower(root.get("title")),
                                "%" + keyword.toLowerCase() + "%"
                        );
    }
}