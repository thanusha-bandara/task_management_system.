package com.esd.task_management_system.serviceImpl;

import com.esd.task_management_system.dto.ProjectDTO;
import com.esd.task_management_system.exception.BadRequestException;
import com.esd.task_management_system.exception.ResourceNotFoundException;
import com.esd.task_management_system.model.Project;
import com.esd.task_management_system.repository.ProjectRepository;
import com.esd.task_management_system.repository.TaskRepository;
import com.esd.task_management_system.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    private static final List<String> VALID_STATUSES = Arrays.asList("ACTIVE", "COMPLETED", "ON_HOLD", "CANCELLED");

    @Override
    public ProjectDTO createProject(ProjectDTO projectDTO) {
        validateStatus(projectDTO.getStatus());

        Project project = Project.builder()
                .name(projectDTO.getName())
                .description(projectDTO.getDescription())
                .status(projectDTO.getStatus().toUpperCase())
                .startDate(projectDTO.getStartDate())
                .endDate(projectDTO.getEndDate())
                .build();

        // Validate date range
        if (project.getStartDate() != null && project.getEndDate() != null &&
                project.getEndDate().isBefore(project.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date.");
        }

        Project saved = projectRepository.save(project);
        return mapToDTO(saved);
    }

    @Override
    public List<ProjectDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectDTO getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id));
        return mapToDTO(project);
    }

    @Override
    public ProjectDTO updateProject(Long id, ProjectDTO projectDTO) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id));

        validateStatus(projectDTO.getStatus());

        if (projectDTO.getStartDate() != null && projectDTO.getEndDate() != null &&
                projectDTO.getEndDate().isBefore(projectDTO.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date.");
        }

        project.setName(projectDTO.getName());
        project.setDescription(projectDTO.getDescription());
        project.setStatus(projectDTO.getStatus().toUpperCase());
        project.setStartDate(projectDTO.getStartDate());
        project.setEndDate(projectDTO.getEndDate());

        Project updated = projectRepository.save(project);
        return mapToDTO(updated);
    }

    @Override
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with ID: " + id);
        }
        projectRepository.deleteById(id);
    }

    @Override
    public List<ProjectDTO> getProjectsByStatus(String status) {
        validateStatus(status);
        return projectRepository.findByStatus(status.toUpperCase())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private void validateStatus(String status) {
        if (!VALID_STATUSES.contains(status.toUpperCase())) {
            throw new BadRequestException("Invalid status. Allowed values: " + VALID_STATUSES);
        }
    }

    private ProjectDTO mapToDTO(Project project) {
        long total = taskRepository.countByProjectId(project.getId());
        long completed = taskRepository.countByProjectIdAndStatus(project.getId(), "DONE");

        return ProjectDTO.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .totalTasks((int) total)
                .completedTasks(completed)
                .build();
    }
}
