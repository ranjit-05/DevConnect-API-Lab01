package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequestDTO;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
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
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository,
                                DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(developerMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId).map(developerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findDistinctBySkillName(skill.trim()).stream()
                .map(developerMapper::toResponse).toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        ensureIdentityAvailable(request.getEmail(), request.getPhoneNumber(), null);
        Developer developer = new Developer();
        applyProfile(developer, request.getName(), request.getEmail(), request.getPhoneNumber(),
                request.getBio(), request.getGithubUrl(), request.getLinkedInUrl(),
                request.getYearsOfExperience(), request.getSkillIds());
        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    public Optional<DeveloperResponseDTO> replaceDeveloper(Long developerId, ReplaceDeveloperRequestDTO request) {
        Optional<Developer> existing = developerRepository.findById(developerId);
        if (existing.isEmpty()) return Optional.empty();

        Developer developer = existing.get();
        ensureIdentityAvailable(request.getEmail(), request.getPhoneNumber(), developerId);
        applyProfile(developer, request.getName(), request.getEmail(), request.getPhoneNumber(),
                request.getBio(), request.getGithubUrl(), request.getLinkedInUrl(),
                request.getYearsOfExperience(), request.getSkillIds());
        return Optional.of(developerMapper.toResponse(developerRepository.saveAndFlush(developer)));
    }

    @Override
    public Optional<DeveloperResponseDTO> patchDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Optional<Developer> existing = developerRepository.findById(developerId);
        if (existing.isEmpty()) return Optional.empty();

        Developer developer = existing.get();
        String email = request.getEmail() == null ? developer.getEmail() : request.getEmail();
        String phone = request.getPhoneNumber() == null ? developer.getPhoneNumber() : request.getPhoneNumber();
        ensureIdentityAvailable(email, phone, developerId);

        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getGithubUrl() != null) developer.setGitHubURL(blankToNull(request.getGithubUrl()));
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(blankToNull(request.getLinkedInUrl()));
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getSkillIds() != null) developer.setSkills(resolveSkills(request.getSkillIds()));

        return Optional.of(developerMapper.toResponse(developerRepository.saveAndFlush(developer)));
    }

    private void applyProfile(Developer developer, String name, String email, String phoneNumber, String bio,
                              String githubUrl, String linkedInUrl, Double yearsOfExperience, List<Long> skillIds) {
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(bio);
        developer.setGitHubURL(blankToNull(githubUrl));
        developer.setLinkedInURL(blankToNull(linkedInUrl));
        developer.setYearsOfExperience(yearsOfExperience);
        developer.setSkills(resolveSkills(skillIds));
    }

    private List<Skill> resolveSkills(List<Long> requestedIds) {
        List<Long> ids = requestedIds == null ? List.of() : requestedIds.stream().distinct().toList();
        if (ids.isEmpty()) return new ArrayList<>();

        Map<Long, Skill> skillsById = new HashMap<>();
        skillRepository.findAllById(ids).forEach(skill -> skillsById.put(skill.getId(), skill));
        List<Long> missingIds = ids.stream().filter(id -> !skillsById.containsKey(id)).toList();
        if (!missingIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown skill IDs: " + missingIds);
        }
        return ids.stream().map(skillsById::get).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    private void ensureIdentityAvailable(String email, String phoneNumber, Long currentDeveloperId) {
        boolean duplicate;
        if (currentDeveloperId == null) {
            duplicate = developerRepository.existsByEmailOrPhoneNumber(email, phoneNumber);
        } else {
            duplicate = developerRepository.existsByEmailAndDeveloperIdNot(email, currentDeveloperId)
                    || developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, currentDeveloperId);
        }
        if (duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number is already in use");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
