package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import java.util.List;

/** Full replacement contract; every required profile field must be supplied. */
public class ReplaceDeveloperRequestDTO {
    @NotBlank @Size(min = 2, max = 100) private String name;
    @NotBlank @Email @Size(max = 255) private String email;
    @NotBlank @Pattern(regexp = "^\\+[1-9]\\d{6,14}$", message = "Use E.164 format, for example +919876543210")
    private String phoneNumber;
    @NotBlank @Size(max = 2000) private String bio;
    @Size(max = 255) private String githubUrl;
    @Size(max = 255) private String linkedInUrl;
    @NotNull @DecimalMin("0.0") @DecimalMax("60.0") private Double yearsOfExperience;
    @Size(max = 100) private List<@NotNull @Positive Long> skillIds;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public List<Long> getSkillIds() { return skillIds; }
    public void setSkillIds(List<Long> skillIds) { this.skillIds = skillIds; }
}
