package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequestDTO;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {
    List<DeveloperResponseDTO> getAllDevelopers();
    Optional<DeveloperResponseDTO> getDeveloperById(Long developerId);
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request);
    Optional<DeveloperResponseDTO> replaceDeveloper(Long developerId, ReplaceDeveloperRequestDTO request);
    Optional<DeveloperResponseDTO> patchDeveloper(Long developerId, PatchDeveloperRequestDTO request);
}
