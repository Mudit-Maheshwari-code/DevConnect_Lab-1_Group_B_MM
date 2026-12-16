package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Request DTO for partial update of an existing Project (PATCH /api/v1/projects/{id}).
 * Omitted fields remain unchanged. Explicit {@code null} clears {@code members}, and is
 * rejected with HTTP 400 for non-nullable fields ({@code title}, {@code description}, {@code status}, {@code ownerId}).
 */
public class ProjectPatchRequestDto {

    private String title;
    private boolean titleProvided;

    private String description;
    private boolean descriptionProvided;

    private ProjectStatus status;
    private boolean statusProvided;

    private Long ownerId;
    private boolean ownerIdProvided;

    private List<ProjectMemberRequestDto> members;
    private boolean membersProvided;

    public ProjectPatchRequestDto() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titleProvided = true;
    }

    @JsonIgnore
    public boolean hasTitle() {
        return titleProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    @JsonIgnore
    public boolean hasDescription() {
        return descriptionProvided;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
        this.statusProvided = true;
    }

    @JsonIgnore
    public boolean hasStatus() {
        return statusProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    @JsonIgnore
    public boolean hasOwnerId() {
        return ownerIdProvided;
    }

    public List<ProjectMemberRequestDto> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDto> members) {
        this.members = members;
        this.membersProvided = true;
    }

    @JsonIgnore
    public boolean hasMembers() {
        return membersProvided;
    }
}
