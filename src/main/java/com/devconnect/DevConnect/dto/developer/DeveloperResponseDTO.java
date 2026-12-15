package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import java.time.LocalDateTime;
import java.util.List;

/** Bounded API representation; relationships are returned as skill names and counts. */
public class DeveloperResponseDTO {
    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private Double yearsOfExperience;
    private String githubUrl;
    private String linkedInUrl;
    private List<String> skills;
    private int activeProjectCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponseDTO() {}

    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.id = developer.getDeveloperId();
        dto.name = developer.getName();
        dto.email = developer.getEmail();
        dto.phoneNumber = developer.getPhoneNumber();
        dto.bio = developer.getBio();
        dto.yearsOfExperience = developer.getYearsOfExperience();
        dto.githubUrl = developer.getGitHubURL();
        dto.linkedInUrl = developer.getLinkedInURL();
        dto.skills = developer.getSkills() == null ? List.of() : developer.getSkills().stream()
                .map(skill -> skill.getName()).sorted(String.CASE_INSENSITIVE_ORDER).toList();
        dto.activeProjectCount = developer.getActiveProjectCount();
        dto.createdAt = developer.getCreatedAt();
        dto.updatedAt = developer.getUpdatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public int getActiveProjectCount() { return activeProjectCount; }
    public void setActiveProjectCount(int activeProjectCount) { this.activeProjectCount = activeProjectCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
