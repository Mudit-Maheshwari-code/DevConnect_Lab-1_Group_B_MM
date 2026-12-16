package com.devconnect.DevConnect.dto;

/**
 * Input representation of a skill in Developer create/update requests.
 * Supports either referencing an existing skill by {@code skillId} or specifying
 * {@code name} (and optional {@code category}) to resolve/create a skill.
 */
public class SkillInputDto {

    private Long skillId;
    private String name;
    private String category;

    public SkillInputDto() {
    }

    public SkillInputDto(Long skillId, String name, String category) {
        this.skillId = skillId;
        this.name = name;
        this.category = category;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
