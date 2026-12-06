package com.darshan.taskmanager.service;

import com.darshan.taskmanager.dto.*;
import com.darshan.taskmanager.entity.*;
import com.darshan.taskmanager.event.TaskEvent;
import com.darshan.taskmanager.exception.ResourceNotFoundException;
import com.darshan.taskmanager.repository.TaskRepository;
import com.darshan.taskmanager.repository.UserRepository;
import com.darshan.taskmanager.specification.TaskSpecification;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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

    // AUTHORIZATION HELPERS

    private User findUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated user not found"
                        )
                );
    }

    private boolean isAdmin(User user) {

        return "ADMIN".equalsIgnoreCase(user.getRole());
    }

    private boolean isCreator(Task task, User user) {

        return task.getCreatedBy().getId().equals(user.getId());
    }

    private boolean isAssignee(Task task, User user) {

        return task.getAssignedTo() != null
                && task.getAssignedTo().getId().equals(user.getId());
    }

    private void checkTaskAccess(Task task, User currentUser) {

        if (!isCreator(task, currentUser)
                && !isAssignee(task, currentUser)) {

            throw new AccessDeniedException(
                    "You are not authorized to access this task"
            );
        }
    }

    private void checkUserAccess(Long requestedUserId, User currentUser) {

        if (!requestedUserId.equals(currentUser.getId())
                && !isAdmin(currentUser)) {

            throw new AccessDeniedException(
                    "You are not authorized to access this user's tasks"
            );
        }
    }

    private void checkCreateAssignment(
            User creator,
            User assignee) {

        if (assignee != null
                && !isAdmin(creator)
                && !assignee.getId().equals(creator.getId())) {

            throw new AccessDeniedException(
                    "Normal users can only assign tasks to themselves"
            );
        }
    }

    // TASK EVENT PUBLISHING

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

    // CREATE TASK

    @CacheEvict(cacheNames = "tasks", allEntries = true)
    public TaskResponse createTask(
            TaskCreateRequest request,
            String creatorEmail) {

        User creator = findUserByEmail(creatorEmail);

        User assignee = request.assignedToId() == null
                ? null
                : findUser(request.assignedToId());

        checkCreateAssignment(creator, assignee);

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

    // GET TASK BY ID

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id, String email) {

        User currentUser = findUserByEmail(email);

        Task task = findTask(id);

        if (!isAdmin(currentUser)) {
            checkTaskAccess(task, currentUser);
        }

        return mapToResponse(task);
    }

    // GET ALL TASKS

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(String email) {

        User currentUser = findUserByEmail(email);

        List<Task> tasks;

        if (isAdmin(currentUser)) {
            tasks = taskRepository.findAll();
        } else {
            tasks = taskRepository.findAccessibleTo(email);
        }

        return tasks.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // SEARCH TASKS WITH PAGINATION AND FILTERING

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
            String keyword,
            String email) {

        User currentUser = findUserByEmail(email);

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page cannot be negative"
            );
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

            throw new IllegalArgumentException(
                    "Invalid sort field"
            );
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

        if (!isAdmin(currentUser)) {
            specification = specification.and(
                    TaskSpecification.accessibleTo(email)
            );
        }

        return taskRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }

    // GET TASKS CREATED BY USER

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksCreatedByUser(
            Long userId,
            String email) {

        User currentUser = findUserByEmail(email);

        checkUserAccess(userId, currentUser);

        findUser(userId);

        return taskRepository.findByCreatedById(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET TASKS ASSIGNED TO USER

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksAssignedToUser(
            Long userId,
            String email) {

        User currentUser = findUserByEmail(email);

        checkUserAccess(userId, currentUser);

        findUser(userId);

        return taskRepository.findByAssignedToId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // UPDATE TASK

    @CacheEvict(cacheNames = "tasks", allEntries = true)
    public TaskResponse updateTask(
            Long id,
            TaskUpdateRequest request,
            String email) {

        User currentUser = findUserByEmail(email);

        Task task = findTask(id);

        boolean admin = isAdmin(currentUser);
        boolean creator = isCreator(task, currentUser);
        boolean assignee = isAssignee(task, currentUser);

        if (!admin && !creator && !assignee) {
            throw new AccessDeniedException(
                    "You are not authorized to update this task"
            );
        }

        User newAssignee = request.assignedToId() == null
                ? null
                : findUser(request.assignedToId());

        boolean assignmentChanged =
                (task.getAssignedTo() == null && newAssignee != null)
                || (task.getAssignedTo() != null && newAssignee == null)
                || (task.getAssignedTo() != null
                    && newAssignee != null
                    && !task.getAssignedTo().getId()
                            .equals(newAssignee.getId()));

        if (assignmentChanged && !admin && !creator) {
            throw new AccessDeniedException(
                    "Only the task creator or an administrator can change the assignee"
            );
        }

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());

        if (assignmentChanged) {
            task.setAssignedTo(newAssignee);
        }

        Task updatedTask = taskRepository.save(task);

        publishTaskEvent(updatedTask, "TASK_UPDATED");

        return mapToResponse(updatedTask);
    }

    // UPDATE TASK STATUS

    @CacheEvict(cacheNames = "tasks", allEntries = true)
    public TaskResponse updateTaskStatus(
            Long id,
            TaskStatusUpdateRequest request,
            String email) {

        User currentUser = findUserByEmail(email);

        Task task = findTask(id);

        if (!isAdmin(currentUser)) {
            checkTaskAccess(task, currentUser);
        }

        task.setStatus(request.status());

        Task updatedTask = taskRepository.save(task);

        String eventType =
                updatedTask.getStatus() == TaskStatus.COMPLETED
                        ? "TASK_COMPLETED"
                        : "TASK_UPDATED";

        publishTaskEvent(updatedTask, eventType);

        return mapToResponse(updatedTask);
    }

    // DELETE TASK

    @CacheEvict(cacheNames = "tasks", allEntries = true)
    public void deleteTask(Long id, String email) {

        User currentUser = findUserByEmail(email);

        if (!isAdmin(currentUser)) {
            throw new AccessDeniedException(
                    "Only administrators can delete tasks"
            );
        }

        Task task = findTask(id);

        publishTaskEvent(task, "TASK_DELETED");

        taskRepository.delete(task);
    }

    // DATABASE HELPERS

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

    // ENTITY TO DTO MAPPING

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