package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public Project getProjectById(Long projectId) {
        return projectStore.get(projectId);
    }

    @Override
    public List<Project> getAllProjectsForDeveloper(Long developerId) {
        List<Project> developerProjects = new ArrayList<>();
        if (developerId == null) {
            return developerProjects;
        }
        for (Project project : projectStore.values()) {
            if (developerId.equals(project.getDeveloperId())) {
                developerProjects.add(project);
            }
        }
        return developerProjects;
    }

    @Override
    public Project createProject(Project newProject) {
        if (newProject == null) {
            return null;
        }

        newProject.setProjectId(idCounter.getAndIncrement());
        if (newProject.getCreatedAt() == null) {
            newProject.setCreatedAt(LocalDateTime.now());
        }
        newProject.setUpdatedAt(LocalDateTime.now());
        projectStore.put(newProject.getProjectId(), newProject);
        return newProject;
    }

    @Override
    public Project updateProject(Long projectId, Project updatedProject) {
        Project existingProject = projectStore.get(projectId);
        if (existingProject == null || updatedProject == null) {
            return null;
        }

        updatedProject.setProjectId(projectId);
        if (updatedProject.getCreatedAt() == null) {
            updatedProject.setCreatedAt(existingProject.getCreatedAt());
        }
        updatedProject.setUpdatedAt(LocalDateTime.now());
        projectStore.put(projectId, updatedProject);
        return updatedProject;
    }

    @Override
    public Project updateProject(Long projectId, Map<String, Object> updatedValues) {
        Project project = projectStore.get(projectId);
        if (project == null || updatedValues == null) {
            return null;
        }

        if (updatedValues.containsKey("developerId")) {
            Object devId = updatedValues.get("developerId");
            project.setDeveloperId(devId == null ? null : Long.valueOf(devId.toString()));
        }
        if (updatedValues.containsKey("title")) {
            project.setTitle(asString(updatedValues.get("title")));
        }
        if (updatedValues.containsKey("description")) {
            project.setDescription(asString(updatedValues.get("description")));
        }
        if (updatedValues.containsKey("status")) {
            project.setStatus(asString(updatedValues.get("status")));
        }
        if (updatedValues.containsKey("techStack")) {
            Object techStackValue = updatedValues.get("techStack");
            if (techStackValue instanceof List<?>) {
                List<String> techStack = new ArrayList<>();
                for (Object tech : (List<?>) techStackValue) {
                    if (tech != null) {
                        techStack.add(tech.toString());
                    }
                }
                project.setTechStack(techStack);
            }
        }
        if (updatedValues.containsKey("repositoryUrl")) {
            project.setRepositoryUrl(asString(updatedValues.get("repositoryUrl")));
        }
        if (updatedValues.containsKey("liveUrl")) {
            project.setLiveUrl(asString(updatedValues.get("liveUrl")));
        }

        project.setUpdatedAt(LocalDateTime.now());
        return project;
    }

    @Override
    public boolean deleteProject(Long projectId) {
        return projectStore.remove(projectId) != null;
    }

    private String asString(Object value) {
        return value == null ? null : value.toString();
    }
}
