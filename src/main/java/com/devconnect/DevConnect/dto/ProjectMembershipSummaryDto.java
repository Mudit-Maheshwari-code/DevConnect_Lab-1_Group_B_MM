package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Bounded summary DTO for a Project in which a Developer is enrolled as a member.
 */
public class ProjectMembershipSummaryDto {

    private Long projectId;
    private String title;
    private ProjectStatus status;
    private MemberRole memberRole;

    public ProjectMembershipSummaryDto() {
    }

    public ProjectMembershipSummaryDto(Long projectId, String title, ProjectStatus status, MemberRole memberRole) {
        this.projectId = projectId;
        this.title = title;
        this.status = status;
        this.memberRole = memberRole;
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

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public void setMemberRole(MemberRole memberRole) {
        this.memberRole = memberRole;
    }
}
