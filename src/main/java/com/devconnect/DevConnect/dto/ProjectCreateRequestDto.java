package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/**
 * Request DTO for creating a new Project (POST /api/v1/projects).
 * Excludes server-controlled fields (projectId, createdAt, updatedAt).
 */
public class ProjectCreateRequestDto {

    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private List<ProjectMemberRequestDto> members;

    public ProjectCreateRequestDto() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<ProjectMemberRequestDto> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDto> members) {
        this.members = members;
    }
}
