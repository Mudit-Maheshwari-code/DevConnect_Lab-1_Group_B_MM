package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.MemberRole;

/**
 * Input representation of a project member assignment in Project requests.
 */
public class ProjectMemberRequestDto {

    private Long developerId;
    private MemberRole memberRole;

    public ProjectMemberRequestDto() {
    }

    public ProjectMemberRequestDto(Long developerId, MemberRole memberRole) {
        this.developerId = developerId;
        this.memberRole = memberRole;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public void setMemberRole(MemberRole memberRole) {
        this.memberRole = memberRole;
    }
}
