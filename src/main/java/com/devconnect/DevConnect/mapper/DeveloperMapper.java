package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class DeveloperMapper {
    public DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setGithubUrl(developer.getGitHubURL());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setSkills(toSkillSummaries(developer.getSkills()));
        dto.setActiveProjectCount(developer.getActiveProjectCount());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());
        return dto;
    }

    private List<SkillSummaryDTO> toSkillSummaries(List<Skill> skills) {
        if (skills == null) return List.of();
        return skills.stream()
                .map(skill -> new SkillSummaryDTO(skill.getId(), skill.getName()))
                .sorted(Comparator.comparing(SkillSummaryDTO::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
