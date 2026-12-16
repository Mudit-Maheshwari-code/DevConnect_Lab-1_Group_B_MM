package com.devconnect.DevConnect.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for Developer endpoints using bounded summary DTOs for relationships.
 */
public class DeveloperResponseDto {

    private Long developerId;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private List<SkillSummaryDto> skills;
    private String linkedInURL;
    private String githubInURL;
    private Double yearsOfExperience;
    private List<ProjectSummaryDto> ownedProjects;
    private List<ProjectMembershipSummaryDto> enrolledProjects;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponseDto() {
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<SkillSummaryDto> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillSummaryDto> skills) {
        this.skills = skills;
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
    }

    public String getGithubInURL() {
        return githubInURL;
    }

    public void setGithubInURL(String githubInURL) {
        this.githubInURL = githubInURL;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<ProjectSummaryDto> getOwnedProjects() {
        return ownedProjects;
    }

    public void setOwnedProjects(List<ProjectSummaryDto> ownedProjects) {
        this.ownedProjects = ownedProjects;
    }

    public List<ProjectMembershipSummaryDto> getEnrolledProjects() {
        return enrolledProjects;
    }

    public void setEnrolledProjects(List<ProjectMembershipSummaryDto> enrolledProjects) {
        this.enrolledProjects = enrolledProjects;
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
