package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/**
 * Request DTO for full replacement of an existing Project (PUT /api/v1/projects/{id}).
 * Requires {@code title}, {@code description}, {@code status}, and {@code ownerId};
 * replaces the full member list (null or empty list clears existing members).
 */
public class ProjectPutRequestDto {

    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private List<ProjectMemberRequestDto> members;

    public ProjectPutRequestDto() {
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
