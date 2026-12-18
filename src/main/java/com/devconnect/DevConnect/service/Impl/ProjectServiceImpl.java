package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    public Project getProjectById(Long id) {
        return projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    @Override
    public List<Project> getProjectsBySkill(String skill) {
        return projectRepository.findBySkill(skill);
    }

    @Override
    public List<Project> getProjectsByDeveloperId(Long id) {
        return projectRepository.findByOwnerDeveloperId(id);
    }

    @Override
    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    @Override
    public Project replaceProject(Long id, Project project) {
        Project existing = getProjectById(id);
        existing.setProjectTitle(project.getProjectTitle());
        existing.setDescription(project.getDescription());
        existing.setGithubUrl(project.getGithubUrl());
        existing.setOwner(project.getOwner());
        if (project.getTechStack() != null) existing.setTechStack(project.getTechStack());
        return projectRepository.save(existing);
    }

    @Override
    public Project updateProject(Long id, Map<String, Object> updatedValues) {
        Project existing = getProjectById(id);
        updatedValues.forEach((key, value) -> {
            switch (key) {
                case "projectTitle" -> existing.setProjectTitle((String) value);
                case "description" -> existing.setDescription((String) value);
                case "githubUrl" -> existing.setGithubUrl((String) value);
                default -> throw new IllegalArgumentException("Unsupported project field: " + key);
            }
        });
        return projectRepository.save(existing);
    }
}
