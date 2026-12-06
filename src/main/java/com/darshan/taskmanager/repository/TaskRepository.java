package com.darshan.taskmanager.repository;

import com.darshan.taskmanager.entity.Task;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends
        JpaRepository<Task, Long>,
        JpaSpecificationExecutor<Task> {

    List<Task> findByCreatedById(Long userId);

    List<Task> findByAssignedToId(Long userId);
}