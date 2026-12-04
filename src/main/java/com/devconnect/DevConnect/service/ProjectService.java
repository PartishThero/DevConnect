package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Project;

import java.util.List;
import java.util.Map;

public interface ProjectService {

    List<Project> getAllProjects();

    Project getProjectById(Long projectId);

    List<Project> getAllProjectsForDeveloper(Long developerId);

    Project createProject(Project newProject);

    Project updateProject(Long projectId, Project updatedProject);

    Project updateProject(Long projectId, Map<String, Object> updatedValues);

    boolean deleteProject(Long projectId);
}
