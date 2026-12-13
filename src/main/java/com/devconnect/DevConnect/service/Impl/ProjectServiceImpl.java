package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        List<ProjectResponseDTO> responses = new ArrayList<>();
        for (Project project : projectRepository.findAll()) {
            responses.add(toResponse(project));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectRepository.findById(projectId).map(this::toResponse).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        List<ProjectResponseDTO> responses = new ArrayList<>();
        for (Project project : projectRepository.findProjectsBySkill(skill)) {
            responses.add(toResponse(project));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjectsForDeveloper(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            return null; // unknown developer -> controller sends 404
        }
        List<ProjectResponseDTO> responses = new ArrayList<>();
        for (Project project : projectRepository.findAllByDeveloperId(developerId)) {
            responses.add(toResponse(project));
        }
        return responses;
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        // Resolve the owner id through the repository before assigning the relationship
        Optional<Developer> owner = developerRepository.findById(requestDTO.getDeveloperId());
        if (owner.isEmpty()) {
            return null; // owner not found -> controller sends 404
        }

        Project project = new Project();
        project.setOwner(owner.get());
        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus() == null ? ProjectStatus.OPEN : requestDTO.getStatus());
        return toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Optional<Project> found = projectRepository.findById(projectId);
        if (found.isEmpty()) {
            return null;
        }
        Optional<Developer> owner = developerRepository.findById(requestDTO.getDeveloperId());
        if (owner.isEmpty()) {
            return null;
        }

        Project project = found.get(); // id and createdAt stay as they are
        project.setOwner(owner.get());
        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus() == null ? ProjectStatus.OPEN : requestDTO.getStatus());
        return toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        Optional<Project> found = projectRepository.findById(projectId);
        if (found.isEmpty()) {
            return null;
        }
        Project project = found.get();

        // null means "not sent" -> leave the existing value as it is
        if (request.getDeveloperId() != null) {
            Optional<Developer> owner = developerRepository.findById(request.getDeveloperId());
            if (owner.isEmpty()) {
                return null;
            }
            project.setOwner(owner.get());
        }
        if (request.getTitle() != null) project.setTitle(request.getTitle());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getStatus() != null) project.setStatus(request.getStatus());
        return toResponse(projectRepository.save(project));
    }

    private ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setProjectId(project.getProjectId());
        response.setDeveloperId(project.getOwner().getDeveloperId());
        response.setTitle(project.getTitle());
        response.setDescription(project.getDescription());
        response.setStatus(project.getStatus());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        return response;
    }
}
