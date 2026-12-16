package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for Project endpoints using bounded summary DTOs for owner and members.
 */
public class ProjectResponseDto {

    private Long projectId;
    private String title;
    private String description;
    private ProjectStatus status;
    private DeveloperSummaryDto owner;
    private List<ProjectMemberResponseDto> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDto() {
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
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

    public DeveloperSummaryDto getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryDto owner) {
        this.owner = owner;
    }

    public List<ProjectMemberResponseDto> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberResponseDto> members) {
        this.members = members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
