package com.devconnect.DevConnect.dto;

import java.util.List;

/**
 * Request DTO for full replacement of an existing Developer (PUT /api/v1/developers/{id}).
 * All editable fields represent the complete target state; omitted or null optional fields
 * reset those fields to null (or empty list for skills), while required fields must be provided.
 */
public class DeveloperPutRequestDto {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private String linkedInURL;
    private String githubInURL;
    private Double yearsOfExperience;
    private List<SkillInputDto> skills;

    public DeveloperPutRequestDto() {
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

    public List<SkillInputDto> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillInputDto> skills) {
        this.skills = skills;
    }
}
