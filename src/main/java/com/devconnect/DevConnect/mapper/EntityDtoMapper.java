package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Maps persistence entities to bounded response DTOs without exposing entity graphs.
 */
@Component
public class EntityDtoMapper {

    public DeveloperResponseDto toDeveloperResponseDto(Developer developer) {
        DeveloperResponseDto dto = new DeveloperResponseDto();
        dto.setDeveloperId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setLinkedInURL(developer.getLinkedInURL());
        dto.setGithubInURL(developer.getGithubInURL());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());

        List<SkillSummaryDto> skills = developer.getSkills() == null
                ? Collections.emptyList()
                : developer.getSkills().stream()
                .map(this::toSkillSummaryDto)
                .toList();
        dto.setSkills(skills);

        List<ProjectSummaryDto> ownedProjects = developer.getOwnedProjects() == null
                ? Collections.emptyList()
                : developer.getOwnedProjects().stream()
                .map(this::toProjectSummaryDto)
                .toList();
        dto.setOwnedProjects(ownedProjects);

        List<ProjectMembershipSummaryDto> enrolledProjects = developer.getEnrolledProjects() == null
                ? Collections.emptyList()
                : developer.getEnrolledProjects().stream()
                .map(this::toProjectMembershipSummaryDto)
                .toList();
        dto.setEnrolledProjects(enrolledProjects);

        return dto;
    }

    public SkillSummaryDto toSkillSummaryDto(Skill skill) {
        return new SkillSummaryDto(
                skill.getSkillId(),
                skill.getName(),
                skill.getCategory()
        );
    }

    public DeveloperSummaryDto toDeveloperSummaryDto(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryDto(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail()
        );
    }

    public ProjectSummaryDto toProjectSummaryDto(Project project) {
        return new ProjectSummaryDto(
                project.getProjectId(),
                project.getTitle(),
                project.getStatus()
        );
    }

    public ProjectMembershipSummaryDto toProjectMembershipSummaryDto(ProjectMember membership) {
        Project project = membership.getProject();
        return new ProjectMembershipSummaryDto(
                project.getProjectId(),
                project.getTitle(),
                project.getStatus(),
                membership.getMemberRole()
        );
    }

    public ProjectMemberResponseDto toProjectMemberResponseDto(ProjectMember member) {
        Developer dev = member.getDeveloper();
        return new ProjectMemberResponseDto(
                member.getId(),
                dev.getDeveloperId(),
                dev.getName(),
                dev.getEmail(),
                member.getMemberRole(),
                member.getJoinedAt()
        );
    }

    public ProjectResponseDto toProjectResponseDto(Project project) {
        ProjectResponseDto dto = new ProjectResponseDto();
        dto.setProjectId(project.getProjectId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setOwner(toDeveloperSummaryDto(project.getOwner()));
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());

        List<ProjectMemberResponseDto> members = project.getMembers() == null
                ? Collections.emptyList()
                : project.getMembers().stream()
                .map(this::toProjectMemberResponseDto)
                .toList();
        dto.setMembers(members);

        return dto;
    }
}
