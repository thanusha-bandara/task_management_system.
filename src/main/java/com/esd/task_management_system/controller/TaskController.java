package com.esd.task_management_system.controller;

import com.esd.task_management_system.dto.ApiResponse;
import com.esd.task_management_system.dto.TaskDTO;
import com.esd.task_management_system.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    // POST /api/tasks
    @PostMapping
    public ResponseEntity<ApiResponse<TaskDTO>> createTask(@Valid @RequestBody TaskDTO taskDTO) {
        TaskDTO created = taskService.createTask(taskDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task created successfully", created));
    }

    // GET /api/tasks
    @GetMapping
    public ResponseEntity<ApiResponse<List<TaskDTO>>> getAllTasks() {
        List<TaskDTO> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(ApiResponse.success("Tasks retrieved successfully", tasks));
    }

    // GET /api/tasks/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskDTO>> getTaskById(@PathVariable Long id) {
        TaskDTO task = taskService.getTaskById(id);
        return ResponseEntity.ok(ApiResponse.success("Task retrieved successfully", task));
    }

    // PUT /api/tasks/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskDTO>> updateTask(@PathVariable Long id,
                                                            @Valid @RequestBody TaskDTO taskDTO) {
        TaskDTO updated = taskService.updateTask(id, taskDTO);
        return ResponseEntity.ok(ApiResponse.success("Task updated successfully", updated));
    }

    // DELETE /api/tasks/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(ApiResponse.success("Task deleted successfully", null));
    }

    // PATCH /api/tasks/{taskId}/assign/{userId}  — Assign task to user
    @PatchMapping("/{taskId}/assign/{userId}")
    public ResponseEntity<ApiResponse<TaskDTO>> assignTaskToUser(@PathVariable Long taskId,
                                                                   @PathVariable Long userId) {
        TaskDTO task = taskService.assignTaskToUser(taskId, userId);
        return ResponseEntity.ok(ApiResponse.success("Task assigned to user successfully", task));
    }

    // PATCH /api/tasks/{taskId}/status  — Update task status (Bonus: Filter by status)
    @PatchMapping("/{taskId}/status")
    public ResponseEntity<ApiResponse<TaskDTO>> updateTaskStatus(@PathVariable Long taskId,
                                                                   @RequestParam String status) {
        TaskDTO task = taskService.updateTaskStatus(taskId, status);
        return ResponseEntity.ok(ApiResponse.success("Task status updated to: " + status, task));
    }

    // GET /api/tasks/project/{projectId}  — Get tasks by project
    @GetMapping("/project/{projectId}")
    public ResponseEntity<ApiResponse<List<TaskDTO>>> getTasksByProject(@PathVariable Long projectId) {
        List<TaskDTO> tasks = taskService.getTasksByProject(projectId);
        return ResponseEntity.ok(ApiResponse.success("Tasks for project retrieved", tasks));
    }

    // GET /api/tasks/user/{userId}  — Get tasks by assigned user
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<TaskDTO>>> getTasksByUser(@PathVariable Long userId) {
        List<TaskDTO> tasks = taskService.getTasksByUser(userId);
        return ResponseEntity.ok(ApiResponse.success("Tasks for user retrieved", tasks));
    }

    // GET /api/tasks/status/{status}  — Filter tasks by status (Bonus)
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<TaskDTO>>> getTasksByStatus(@PathVariable String status) {
        List<TaskDTO> tasks = taskService.getTasksByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Tasks with status: " + status, tasks));
    }

    // GET /api/tasks/project/{projectId}/status/{status}  — Filter by project AND status
    @GetMapping("/project/{projectId}/status/{status}")
    public ResponseEntity<ApiResponse<List<TaskDTO>>> getTasksByProjectAndStatus(
            @PathVariable Long projectId,
            @PathVariable String status) {
        List<TaskDTO> tasks = taskService.getTasksByProjectAndStatus(projectId, status);
        return ResponseEntity.ok(ApiResponse.success("Filtered tasks retrieved", tasks));
    }
}
