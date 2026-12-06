package com.darshan.taskmanager.repository;

import com.darshan.taskmanager.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long>,
        JpaSpecificationExecutor<Task> {

    List<Task> findByCreatedById(Long userId);

    List<Task> findByAssignedToId(Long userId);

    @Query("""
            SELECT t
            FROM Task t
            LEFT JOIN t.assignedTo a
            WHERE t.createdBy.email = :email
               OR a.email = :email
            """)
    List<Task> findAccessibleTo(@Param("email") String email);
}