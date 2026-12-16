package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.ProjectCreateRequestDto;
import com.devconnect.DevConnect.dto.ProjectMemberRequestDto;
import com.devconnect.DevConnect.dto.ProjectPatchRequestDto;
import com.devconnect.DevConnect.dto.ProjectPutRequestDto;
import com.devconnect.DevConnect.dto.ProjectResponseDto;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.EntityDtoMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final EntityDtoMapper mapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              EntityDtoMapper mapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public ProjectResponseDto createProject(ProjectCreateRequestDto request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        String title = requireNonBlank(request.getTitle(), "title");
        String description = requireNonBlank(request.getDescription(), "description");
        Long ownerId = requireNonNull(request.getOwnerId(), "ownerId");
        Developer owner = findDeveloperOrThrow(ownerId, "Owner developer not found with id: " + ownerId);

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(description);
        project.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        project.setMembers(buildProjectMembers(project, request.getMembers()));

        Project saved = projectRepository.save(project);
        return mapper.toProjectResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(mapper::toProjectResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDto getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return mapper.toProjectResponseDto(project);
    }

    @Override
    @Transactional
    public ProjectResponseDto replaceProject(Long projectId, ProjectPutRequestDto request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Project existing = findProjectOrThrow(projectId);

        String title = requireNonBlank(request.getTitle(), "title");
        String description = requireNonBlank(request.getDescription(), "description");
        ProjectStatus status = requireNonNull(request.getStatus(), "status");
        Long ownerId = requireNonNull(request.getOwnerId(), "ownerId");
        Developer owner = findDeveloperOrThrow(ownerId, "Owner developer not found with id: " + ownerId);

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setStatus(status);
        existing.setOwner(owner);
        replaceMembers(existing, request.getMembers());

        Project saved = projectRepository.saveAndFlush(existing);
        return mapper.toProjectResponseDto(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDto updateProject(Long projectId, ProjectPatchRequestDto request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Project existing = findProjectOrThrow(projectId);

        if (request.hasTitle()) {
            existing.setTitle(requireNonBlank(request.getTitle(), "title"));
        }
        if (request.hasDescription()) {
            existing.setDescription(requireNonBlank(request.getDescription(), "description"));
        }
        if (request.hasStatus()) {
            existing.setStatus(requireNonNull(request.getStatus(), "status"));
        }
        if (request.hasOwnerId()) {
            Long ownerId = requireNonNull(request.getOwnerId(), "ownerId");
            existing.setOwner(findDeveloperOrThrow(ownerId, "Owner developer not found with id: " + ownerId));
        }
        if (request.hasMembers()) {
            replaceMembers(existing, request.getMembers());
        }

        Project saved = projectRepository.saveAndFlush(existing);
        return mapper.toProjectResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank.");
        }
        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(mapper::toProjectResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(mapper::toProjectResponseDto)
                .toList();
    }

    private void replaceMembers(Project project, List<ProjectMemberRequestDto> memberRequests) {
        // Flush orphan removals first so re-adding the same developer does not collide with uc_project_memner.
        if (!project.getMembers().isEmpty()) {
            project.getMembers().clear();
            projectRepository.saveAndFlush(project);
        }
        List<ProjectMember> newMembers = buildProjectMembers(project, memberRequests);
        project.getMembers().addAll(newMembers);
    }

    private List<ProjectMember> buildProjectMembers(Project project, List<ProjectMemberRequestDto> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> seenDeveloperIds = new HashSet<>();
        List<ProjectMember> members = new ArrayList<>();
        for (ProjectMemberRequestDto memberReq : memberRequests) {
            if (memberReq == null || memberReq.getDeveloperId() == null) {
                throw new BadRequestException("Each project member must specify developerId.");
            }
            Long devId = memberReq.getDeveloperId();
            if (!seenDeveloperIds.add(devId)) {
                throw new ConflictException("Duplicate developer in project members: " + devId);
            }
            Developer memberDev = findDeveloperOrThrow(devId, "Member developer not found with id: " + devId);
            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setDeveloper(memberDev);
            member.setMemberRole(memberReq.getMemberRole() != null ? memberReq.getMemberRole() : MemberRole.CONTRIBUTOR);
            members.add(member);
        }
        return members;
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId, String message) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(message));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Field '" + fieldName + "' must not be null or blank.");
        }
        return value.trim();
    }

    private <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new BadRequestException("Field '" + fieldName + "' must not be null.");
        }
        return value;
    }
}
