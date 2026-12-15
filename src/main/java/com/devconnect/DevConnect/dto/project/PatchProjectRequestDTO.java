package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import java.util.List;

/** Null or omitted fields are unchanged; an empty techStackIds list clears the stack. */
public class PatchProjectRequestDTO {
    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 200) private String projectTitle;
    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 10000) private String description;
    @Size(max = 255) private String githubUrl;
    @Positive private Long ownerId;
    @Size(max = 100) private List<@NotNull @Positive Long> techStackIds;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public List<Long> getTechStackIds() { return techStackIds; }
    public void setTechStackIds(List<Long> techStackIds) { this.techStackIds = techStackIds; }
}
