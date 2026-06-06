package com.esd.task_management_system.serviceImpl;

import com.esd.task_management_system.dto.TaskDTO;
import com.esd.task_management_system.exception.BadRequestException;
import com.esd.task_management_system.exception.ResourceNotFoundException;
import com.esd.task_management_system.model.Project;
import com.esd.task_management_system.model.Task;
import com.esd.task_management_system.model.User;
import com.esd.task_management_system.repository.ProjectRepository;
import com.esd.task_management_system.repository.TaskRepository;
import com.esd.task_management_system.repository.UserRepository;
import com.esd.task_management_system.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    private static final List<String> VALID_STATUSES = Arrays.asList("TODO", "IN_PROGRESS", "REVIEW", "DONE");
    private static final List<String> VALID_PRIORITIES = Arrays.asList("LOW", "MEDIUM", "HIGH", "CRITICAL");

    @Override
    public TaskDTO createTask(TaskDTO taskDTO) {
        validateStatus(taskDTO.getStatus());
        validatePriority(taskDTO.getPriority());

        Project project = projectRepository.findById(taskDTO.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + taskDTO.getProjectId()));

        // Business Logic: Cannot add task to a CANCELLED/COMPLETED project
        if (project.getStatus().equals("CANCELLED")) {
            throw new BadRequestException("Cannot add tasks to a CANCELLED project.");
        }

        Task task = Task.builder()
                .title(taskDTO.getTitle())
                .description(taskDTO.getDescription())
                .status(taskDTO.getStatus().toUpperCase())
                .priority(taskDTO.getPriority().toUpperCase())
                .dueDate(taskDTO.getDueDate())
                .project(project)
                .build();

        // Optionally assign user if provided
        if (taskDTO.getAssignedUserId() != null) {
            User user = userRepository.findById(taskDTO.getAssignedUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + taskDTO.getAssignedUserId()));
            task.setAssignedUser(user);
        }

        Task saved = taskRepository.save(task);
        return mapToDTO(saved);
    }

    @Override
    public List<TaskDTO> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public TaskDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + id));
        return mapToDTO(task);
    }

    @Override
    public TaskDTO updateTask(Long id, TaskDTO taskDTO) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + id));

        validateStatus(taskDTO.getStatus());
        validatePriority(taskDTO.getPriority());

        Project project = projectRepository.findById(taskDTO.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + taskDTO.getProjectId()));

        task.setTitle(taskDTO.getTitle());
        task.setDescription(taskDTO.getDescription());
        task.setStatus(taskDTO.getStatus().toUpperCase());
        task.setPriority(taskDTO.getPriority().toUpperCase());
        task.setDueDate(taskDTO.getDueDate());
        task.setProject(project);

        if (taskDTO.getAssignedUserId() != null) {
            User user = userRepository.findById(taskDTO.getAssignedUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + taskDTO.getAssignedUserId()));
            task.setAssignedUser(user);
        } else {
            task.setAssignedUser(null);
        }

        Task updated = taskRepository.save(task);
        return mapToDTO(updated);
    }

    @Override
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with ID: " + id);
        }
        taskRepository.deleteById(id);
    }

    @Override
    public TaskDTO assignTaskToUser(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + taskId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // Business Logic: Cannot assign a DONE task
        if (task.getStatus().equals("DONE")) {
            throw new BadRequestException("Cannot assign a completed task.");
        }

        task.setAssignedUser(user);
        Task saved = taskRepository.save(task);
        return mapToDTO(saved);
    }

    @Override
    public TaskDTO updateTaskStatus(Long taskId, String status) {
        validateStatus(status);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + taskId));

        // Business Logic: Enforce status transition rules
        String currentStatus = task.getStatus();
        String newStatus = status.toUpperCase();

        if (currentStatus.equals("DONE") && !newStatus.equals("DONE")) {
            throw new BadRequestException("Cannot reopen a completed (DONE) task. Create a new task instead.");
        }

        task.setStatus(newStatus);
        Task saved = taskRepository.save(task);
        return mapToDTO(saved);
    }

    @Override
    public List<TaskDTO> getTasksByProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with ID: " + projectId);
        }
        return taskRepository.findByProjectId(projectId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskDTO> getTasksByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
        return taskRepository.findByAssignedUserId(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskDTO> getTasksByStatus(String status) {
        validateStatus(status);
        return taskRepository.findByStatus(status.toUpperCase())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskDTO> getTasksByProjectAndStatus(Long projectId, String status) {
        validateStatus(status);
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with ID: " + projectId);
        }
        return taskRepository.findByProjectIdAndStatus(projectId, status.toUpperCase())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private void validateStatus(String status) {
        if (!VALID_STATUSES.contains(status.toUpperCase())) {
            throw new BadRequestException("Invalid status. Allowed values: " + VALID_STATUSES);
        }
    }

    private void validatePriority(String priority) {
        if (!VALID_PRIORITIES.contains(priority.toUpperCase())) {
            throw new BadRequestException("Invalid priority. Allowed values: " + VALID_PRIORITIES);
        }
    }

    private TaskDTO mapToDTO(Task task) {
        TaskDTO dto = TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .build();

        if (task.getAssignedUser() != null) {
            dto.setAssignedUserId(task.getAssignedUser().getId());
            dto.setAssignedUserName(task.getAssignedUser().getName());
        }

        return dto;
    }
}
