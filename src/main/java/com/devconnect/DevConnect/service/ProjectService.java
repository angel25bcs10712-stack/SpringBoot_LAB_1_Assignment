package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;

import java.util.List;
import java.util.Map;

public interface ProjectService {

    public List<ProjectResponseDTO> getAllProjects();

    public ProjectResponseDTO getProjectById(Long id);

    public List<ProjectResponseDTO> getProjectsBySkill(String skill);

    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id);

    public ProjectResponseDTO createProject(CreateProjectRequestDTO project);

    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO project);

    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request);

}
