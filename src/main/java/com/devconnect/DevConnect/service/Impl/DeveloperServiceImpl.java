package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.exception.DuplicateDeveloperException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        List<DeveloperResponseDTO> responses = new ArrayList<>();
        for (Developer developer : developerRepository.findAll()) {
            responses.add(toResponse(developer));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return developerRepository.findById(developerId).map(this::toResponse).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        List<DeveloperResponseDTO> responses = new ArrayList<>();
        for (Developer developer : developerRepository.findDevelopersBySkill(skill)) {
            responses.add(toResponse(developer));
        }
        return responses;
    }

    @Override
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        checkDuplicates(requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getLinkedInUrl(), requestDTO.getGitHubUrl(), null);

        Developer developer = new Developer();
        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        developer.setSkills(resolveSkills(requestDTO.getSkillIds()));

        return toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Optional<Developer> found = developerRepository.findById(developerId);
        if (found.isEmpty()) {
            return null;
        }
        checkDuplicates(requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getLinkedInUrl(), requestDTO.getGitHubUrl(), developerId);

        Developer developer = found.get();
        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        developer.setSkills(resolveSkills(requestDTO.getSkillIds()));
        return toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Optional<Developer> found = developerRepository.findById(developerId);
        if (found.isEmpty()) {
            return null;
        }

        Developer developer = found.get();

        // Work out the final values first, so the duplicate check runs before we change anything
        String email = request.getEmail() != null ? request.getEmail() : developer.getEmail();
        String phoneNumber = request.getPhoneNumber() != null ? request.getPhoneNumber() : developer.getPhoneNumber();
        String linkedInUrl = request.getLinkedInUrl() != null ? request.getLinkedInUrl() : developer.getLinkedInURL();
        String gitHubUrl = request.getGitHubUrl() != null ? request.getGitHubUrl() : developer.getGithubInURL();
        checkDuplicates(email, phoneNumber, linkedInUrl, gitHubUrl, developerId);

        // null means "not sent" -> leave the existing value as it is
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getCity() != null) developer.setCity(request.getCity());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getSkillIds() != null) developer.setSkills(resolveSkills(request.getSkillIds()));
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setLinkedInURL(linkedInUrl);
        developer.setGithubInURL(gitHubUrl);

        return toResponse(developerRepository.save(developer));
    }

    /**
     * Throws if another developer already uses this email / phone / linkedin / github.
     * ownId is the developer being updated (null when creating a new one).
     */
    private void checkDuplicates(String email, String phoneNumber, String linkedInUrl, String gitHubUrl, Long ownId) {
        if (usedByAnother(developerRepository.findByEmail(email), ownId)
                || usedByAnother(developerRepository.findByPhoneNumber(phoneNumber), ownId)
                || (linkedInUrl != null && usedByAnother(developerRepository.findByLinkedInURL(linkedInUrl), ownId))
                || (gitHubUrl != null && usedByAnother(developerRepository.findByGithubInURL(gitHubUrl), ownId))) {
            throw new DuplicateDeveloperException();
        }
    }

    private boolean usedByAnother(Optional<Developer> found, Long ownId) {
        return found.isPresent() && !found.get().getDeveloperId().equals(ownId);
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> uniqueSkillIds = new ArrayList<>();
        for (Long skillId : skillIds) {
            if (!uniqueSkillIds.contains(skillId)) {
                uniqueSkillIds.add(skillId);
            }
        }
        List<Skill> skills = skillRepository.findAllById(uniqueSkillIds);
        if (skills.size() != uniqueSkillIds.size()) {
            throw new IllegalArgumentException("One or more skill IDs do not exist");
        }
        return skills;
    }

    private DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setDeveloperId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGitHubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        List<SkillSummaryDTO> skills = new ArrayList<>();
        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                skills.add(new SkillSummaryDTO(skill.getSkillId(), skill.getName(), skill.getCategory()));
            }
        }
        response.setSkills(skills);
        return response;
    }

}
