package com.esd.task_management_system.repository;

import com.esd.task_management_system.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);
    List<Task> findByAssignedUserId(Long userId);
    List<Task> findByStatus(String status);
    List<Task> findByPriority(String priority);
    List<Task> findByProjectIdAndStatus(Long projectId, String status);
    long countByProjectIdAndStatus(Long projectId, String status);
    long countByProjectId(Long projectId);
}
