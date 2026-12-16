package com.devconnect.DevConnect.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Request DTO for partial update of an existing Developer (PATCH /api/v1/developers/{id}).
 * Omitted fields keep their existing values. Explicit {@code null} clears nullable fields
 * ({@code city}, {@code linkedInURL}, {@code githubInURL}, {@code yearsOfExperience}, {@code skills})
 * and is rejected with HTTP 400 for non-nullable fields ({@code name}, {@code email}, {@code phoneNumber}, {@code bio}).
 */
public class DeveloperPatchRequestDto {

    private String name;
    private boolean nameProvided;

    private String email;
    private boolean emailProvided;

    private String phoneNumber;
    private boolean phoneNumberProvided;

    private String bio;
    private boolean bioProvided;

    private String city;
    private boolean cityProvided;

    private String linkedInURL;
    private boolean linkedInURLProvided;

    private String githubInURL;
    private boolean githubInURLProvided;

    private Double yearsOfExperience;
    private boolean yearsOfExperienceProvided;

    private List<SkillInputDto> skills;
    private boolean skillsProvided;

    public DeveloperPatchRequestDto() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    @JsonIgnore
    public boolean hasName() {
        return nameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    @JsonIgnore
    public boolean hasEmail() {
        return emailProvided;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    @JsonIgnore
    public boolean hasPhoneNumber() {
        return phoneNumberProvided;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    @JsonIgnore
    public boolean hasBio() {
        return bioProvided;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.cityProvided = true;
    }

    @JsonIgnore
    public boolean hasCity() {
        return cityProvided;
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
        this.linkedInURLProvided = true;
    }

    @JsonIgnore
    public boolean hasLinkedInURL() {
        return linkedInURLProvided;
    }

    public String getGithubInURL() {
        return githubInURL;
    }

    public void setGithubInURL(String githubInURL) {
        this.githubInURL = githubInURL;
        this.githubInURLProvided = true;
    }

    @JsonIgnore
    public boolean hasGithubInURL() {
        return githubInURLProvided;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    @JsonIgnore
    public boolean hasYearsOfExperience() {
        return yearsOfExperienceProvided;
    }

    public List<SkillInputDto> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillInputDto> skills) {
        this.skills = skills;
        this.skillsProvided = true;
    }

    @JsonIgnore
    public boolean hasSkills() {
        return skillsProvided;
    }
}
