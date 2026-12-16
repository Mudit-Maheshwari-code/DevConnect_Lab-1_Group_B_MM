package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Bounded summary DTO for a Project owned by a Developer.
 */
public class ProjectSummaryDto {

    private Long projectId;
    private String title;
    private ProjectStatus status;

    public ProjectSummaryDto() {
    }

    public ProjectSummaryDto(Long projectId, String title, ProjectStatus status) {
        this.projectId = projectId;
        this.title = title;
        this.status = status;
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

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }
}
