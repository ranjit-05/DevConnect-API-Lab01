package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class ProjectMapper {
    public ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setId(project.getProjectId());
        dto.setProjectTitle(project.getProjectTitle());
        dto.setDescription(project.getDescription());
        dto.setGithubUrl(project.getGithubUrl());
        dto.setOwnerId(project.getOwner().getDeveloperId());
        dto.setOwnerName(project.getOwner().getName());
        dto.setTechStack(toSkillSummaries(project.getTechStack()));
        dto.setCreatedAt(project.getCreatedAt());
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
