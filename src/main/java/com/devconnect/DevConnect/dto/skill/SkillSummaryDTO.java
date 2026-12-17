package com.devconnect.DevConnect.dto.skill;

/** Bounded reference for a skill related to a developer or project. */
public class SkillSummaryDTO {
    private Long id;
    private String name;

    public SkillSummaryDTO() {}

    public SkillSummaryDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
