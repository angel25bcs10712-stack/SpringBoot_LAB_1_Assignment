package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return projectRepository.findById(id).map(ProjectResponseDTO::from).orElse(null);
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findBySkillName(skill).stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (developerRepository.findById(id).isEmpty()) return List.of();
        return projectRepository.findByDeveloperId(id).stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Optional<Developer> owner = developerRepository.findById(request.getOwnerId());
        if (owner.isEmpty()) return null;
        if (projectRepository.existsByProjectTitleIgnoreCase(request.getProjectTitle())) return null;

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner.get());
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(resolveSkills(request.getTechStack()));
        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Optional<Project> existing = projectRepository.findById(id);
        Optional<Developer> owner = developerRepository.findById(request.getOwnerId());
        if (existing.isEmpty() || owner.isEmpty()) return null;

        if (projectRepository.existsByProjectTitleIgnoreCase(request.getProjectTitle())
                && !existing.get().getProjectTitle().equalsIgnoreCase(request.getProjectTitle())) return null;

        Project project = existing.get();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner.get());
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(resolveSkills(request.getTechStack()));
        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Optional<Project> existing = projectRepository.findById(id);
        if (existing.isEmpty()) return null;

        Project project = existing.get();
        if (request.getProjectTitle() != null) {
            if (projectRepository.existsByProjectTitleIgnoreCase(request.getProjectTitle())
                    && !project.getProjectTitle().equalsIgnoreCase(request.getProjectTitle())) return null;
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        if (request.getOwnerId() != null) {
            Optional<Developer> owner = developerRepository.findById(request.getOwnerId());
            if (owner.isEmpty()) return null;
            project.setOwner(owner.get());
        }
        if (request.getTechStack() != null) project.setTechStack(resolveSkills(request.getTechStack()));
        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    private List<Skill> resolveSkills(List<String> names) {
        if (names == null) return new ArrayList<>();
        List<Skill> result = new ArrayList<>();
        for (String name : names) {
            if (name == null || name.isBlank()) continue;
            Skill skill = skillRepository.findByNameIgnoreCase(name.trim())
                    .orElseGet(() -> skillRepository.save(new Skill(name.trim(), "General")));
            if (!result.contains(skill)) result.add(skill);
        }
        return result;
    }
}
