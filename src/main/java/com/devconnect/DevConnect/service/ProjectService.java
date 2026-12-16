package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.ProjectCreateRequestDto;
import com.devconnect.DevConnect.dto.ProjectPatchRequestDto;
import com.devconnect.DevConnect.dto.ProjectPutRequestDto;
import com.devconnect.DevConnect.dto.ProjectResponseDto;

import java.util.List;

public interface ProjectService {

    ProjectResponseDto createProject(ProjectCreateRequestDto request);

    List<ProjectResponseDto> getAllProjects();

    ProjectResponseDto getProjectById(Long projectId);

    ProjectResponseDto replaceProject(Long projectId, ProjectPutRequestDto request);

    ProjectResponseDto updateProject(Long projectId, ProjectPatchRequestDto request);

    List<ProjectResponseDto> getProjectsBySkill(String skill);

    List<ProjectResponseDto> getProjectsByDeveloperId(Long developerId);
}
