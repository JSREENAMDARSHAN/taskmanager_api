package com.darshan.taskmanager.service;

import com.darshan.taskmanager.dto.*;
import com.darshan.taskmanager.entity.*;
import com.darshan.taskmanager.exception.ResourceNotFoundException;
import com.darshan.taskmanager.repository.TaskRepository;
import com.darshan.taskmanager.repository.UserRepository;
import com.darshan.taskmanager.specification.TaskSpecification;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import com.darshan.taskmanager.event.TaskEvent;

import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.UUID;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TaskService(
        TaskRepository taskRepository,
        UserRepository userRepository,
        ApplicationEventPublisher eventPublisher) {

    this.taskRepository = taskRepository;
    this.userRepository = userRepository;
    this.eventPublisher = eventPublisher;
}
private void publishTaskEvent(Task task, String eventType) {

    TaskEvent event = new TaskEvent(
            UUID.randomUUID().toString(),
            task.getId(),
            eventType,
            task.getTitle(),
            task.getCreatedBy().getId(),
            task.getAssignedTo() != null
                    ? task.getAssignedTo().getId()
                    : null,
            LocalDateTime.now()
    );

    eventPublisher.publishEvent(event);
}
    @CacheEvict(cacheNames = "tasks", allEntries = true)
    public TaskResponse createTask(TaskCreateRequest request) {

        User creator = findUser(request.createdById());

        User assignee = request.assignedToId() == null
                ? null
                : findUser(request.assignedToId());

        Task task = new Task();

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setStatus(TaskStatus.TODO);
        task.setDueDate(request.dueDate());
        task.setCreatedBy(creator);
        task.setAssignedTo(assignee);

        Task savedTask = taskRepository.save(task);

publishTaskEvent(savedTask, "TASK_CREATED");

return mapToResponse(savedTask);
    }

    @Cacheable(
            cacheNames = "tasks",
            key = "#id",
            unless = "#result == null"
    )
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {

        return mapToResponse(findTask(id));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks() {

        return taskRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> searchTasks(
            int page,
            int size,
            String sortBy,
            String direction,
            TaskStatus status,
            TaskPriority priority,
            Long createdById,
            Long assignedToId,
            String keyword) {

        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (!List.of(
                "id",
                "title",
                "status",
                "priority",
                "dueDate",
                "createdAt",
                "updatedAt"
        ).contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field");
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Direction must be ASC or DESC"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Specification<Task> specification =
                Specification.where(TaskSpecification.hasStatus(status))
                        .and(TaskSpecification.hasPriority(priority))
                        .and(TaskSpecification.createdBy(createdById))
                        .and(TaskSpecification.assignedTo(assignedToId))
                        .and(TaskSpecification.titleContains(keyword));

        return taskRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksCreatedByUser(Long userId) {

        findUser(userId);

        return taskRepository.findByCreatedById(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksAssignedToUser(Long userId) {

        findUser(userId);

        return taskRepository.findByAssignedToId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @CacheEvict(cacheNames = "tasks", allEntries = true)
    public TaskResponse updateTask(
            Long id,
            TaskUpdateRequest request) {

        Task task = findTask(id);

        User assignee = request.assignedToId() == null
                ? null
                : findUser(request.assignedToId());

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        task.setAssignedTo(assignee);

        return mapToResponse(taskRepository.save(task));
    }

    @CacheEvict(cacheNames = "tasks", allEntries = true)
    public TaskResponse updateTaskStatus(
            Long id,
            TaskStatusUpdateRequest request) {

        Task task = findTask(id);

        task.setStatus(request.status());

        Task updatedTask = taskRepository.save(task);

String eventType = updatedTask.getStatus() == TaskStatus.COMPLETED
        ? "TASK_COMPLETED"
        : "TASK_UPDATED";

publishTaskEvent(updatedTask, eventType);

return mapToResponse(updatedTask);
    }

    @CacheEvict(cacheNames = "tasks", allEntries = true)
    public void deleteTask(Long id) {

        Task task = findTask(id);

        publishTaskEvent(task, "TASK_DELETED");

taskRepository.delete(task);
    }

    private Task findTask(Long id) {

        return taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with ID: " + id
                        )
                );
    }

    private User findUser(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );
    }

    private TaskResponse mapToResponse(Task task) {

        User creator = task.getCreatedBy();
        User assignee = task.getAssignedTo();

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),

                creator.getId(),
                creator.getName(),

                assignee != null ? assignee.getId() : null,
                assignee != null ? assignee.getName() : null,

                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}