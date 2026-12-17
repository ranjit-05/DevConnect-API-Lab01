package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository,
                              SkillRepository skillRepository, ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(projectMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponseDTO> getProjectById(Long id) {
        return projectRepository.findById(id).map(projectMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findDistinctByTechStackSkillName(skill.trim()).stream()
                .map(projectMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Developer " + developerId + " was not found");
        }
        return projectRepository.findDistinctByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse).toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(blankToNull(request.getGithubUrl()));
        project.setOwner(resolveOwner(request.getOwnerId()));
        project.setTechStack(resolveSkills(request.getTechStackIds()));
        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    public Optional<ProjectResponseDTO> replaceProject(Long id, ReplaceProjectRequestDTO request) {
        Optional<Project> existing = projectRepository.findById(id);
        if (existing.isEmpty()) return Optional.empty();

        Project project = existing.get();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(blankToNull(request.getGithubUrl()));
        project.setOwner(resolveOwner(request.getOwnerId()));
        project.setTechStack(resolveSkills(request.getTechStackIds()));
        return Optional.of(projectMapper.toResponse(projectRepository.saveAndFlush(project)));
    }

    @Override
    public Optional<ProjectResponseDTO> patchProject(Long id, PatchProjectRequestDTO request) {
        Optional<Project> existing = projectRepository.findById(id);
        if (existing.isEmpty()) return Optional.empty();

        Project project = existing.get();
        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getGithubUrl() != null) project.setGithubUrl(blankToNull(request.getGithubUrl()));
        if (request.getOwnerId() != null) project.setOwner(resolveOwner(request.getOwnerId()));
        if (request.getTechStackIds() != null) project.setTechStack(resolveSkills(request.getTechStackIds()));
        return Optional.of(projectMapper.toResponse(projectRepository.saveAndFlush(project)));
    }

    private Developer resolveOwner(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Developer " + ownerId + " was not found"));
    }

    private List<Skill> resolveSkills(List<Long> requestedIds) {
        List<Long> ids = requestedIds == null ? List.of() : requestedIds.stream().distinct().toList();
        if (ids.isEmpty()) return new ArrayList<>();

        Map<Long, Skill> skillsById = new HashMap<>();
        skillRepository.findAllById(ids).forEach(skill -> skillsById.put(skill.getId(), skill));
        List<Long> missingIds = ids.stream().filter(skillId -> !skillsById.containsKey(skillId)).toList();
        if (!missingIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown skill IDs: " + missingIds);
        }
        return ids.stream().map(skillsById::get).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
