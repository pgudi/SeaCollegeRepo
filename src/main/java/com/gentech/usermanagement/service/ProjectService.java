package com.gentech.usermanagement.service;

import com.gentech.usermanagement.entity.Project;

import java.util.List;
import java.util.Map;

public interface ProjectService {
    Project createProject(Project project);

    List<Project> getAllProject();

    Project getProjectById(Long id);

    Project updateProject(Long id, Project project);

    void deleteProject(Long id);

    List<Project> getProjectsByProjectTitle(String projectTitle, String columnName, String sortingOrder);

    List<Project> getProjectsByProjectDomain(String projectDomain, String columnName, String sortingOrder);

    Project updateProjectByFields(Long id, Map<String, Object> fields);
}
