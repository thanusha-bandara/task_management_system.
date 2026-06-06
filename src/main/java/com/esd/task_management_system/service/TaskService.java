package com.esd.task_management_system.service;

import com.esd.task_management_system.dto.TaskDTO;

import java.util.List;

public interface TaskService {
    TaskDTO createTask(TaskDTO taskDTO);
    List<TaskDTO> getAllTasks();
    TaskDTO getTaskById(Long id);
    TaskDTO updateTask(Long id, TaskDTO taskDTO);
    void deleteTask(Long id);

    // Business logic methods
    TaskDTO assignTaskToUser(Long taskId, Long userId);
    TaskDTO updateTaskStatus(Long taskId, String status);
    List<TaskDTO> getTasksByProject(Long projectId);
    List<TaskDTO> getTasksByUser(Long userId);
    List<TaskDTO> getTasksByStatus(String status);
    List<TaskDTO> getTasksByProjectAndStatus(Long projectId, String status);
}
