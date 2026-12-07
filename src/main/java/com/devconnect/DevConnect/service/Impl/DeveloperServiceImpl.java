package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    public Developer getDeveloperByID(Long developerId) {
        try {
            return developerRepository.getReferenceById(developerId);
        } catch (EntityNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill);
    }

    @Override
    public Developer addDeveloper(Developer newDeveloper) {
        // Duplicate Check
        if (developerRepository.findByEmailOrPhoneNumber(newDeveloper.getEmail(),
                newDeveloper.getPhoneNumber()).isPresent()) {
            return null;
        }

        return developerRepository.save(newDeveloper);
    }

    @Override
    public Developer replaceDeveloper(Long developerId, Developer newDeveloper) {
        if (newDeveloper == null || !developerRepository.existsById(developerId)) {
            return null;
        }

        newDeveloper.setDeveloperId(developerId);
        return developerRepository.save(newDeveloper);
    }

    @Override
    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        Optional<Developer> existingDeveloper = developerRepository.findById(developerId);
        if (existingDeveloper.isEmpty() || updatedValues == null) {
            return null;
        }

        Developer developer = existingDeveloper.get();

        if (updatedValues.containsKey("name")) {
            developer.setName(asString(updatedValues.get("name")));
        }
        if (updatedValues.containsKey("email")) {
            developer.setEmail(asString(updatedValues.get("email")));
        }
        if (updatedValues.containsKey("phoneNumber")) {
            developer.setPhoneNumber(asString(updatedValues.get("phoneNumber")));
        }
        if (updatedValues.containsKey("bio")) {
            developer.setBio(asString(updatedValues.get("bio")));
        }
        if (updatedValues.containsKey("city")) {
            developer.setCity(asString(updatedValues.get("city")));
        }
        if (updatedValues.containsKey("skills")) {
            Object skillsValue = updatedValues.get("skills");
            if (skillsValue instanceof List<?>) {
                List<Skill> skills = new ArrayList<>();
                for (Object item : (List<?>) skillsValue) {
                    if (item instanceof Skill skill) {
                        skills.add(skill);
                    } else if (item instanceof Map<?, ?> skillMap) {
                        String name = asString(skillMap.get("name"));
                        String category = asString(skillMap.get("category"));
                        if (name != null) {
                            Skill skill = new Skill(name, category != null ? category : "General");
                            Object skillId = skillMap.get("skillId");
                            if (skillId != null) {
                                skill.setSkillId(Long.valueOf(skillId.toString()));
                            }
                            skills.add(skill);
                        }
                    } else if (item != null) {
                        skills.add(new Skill(item.toString(), "General"));
                    }
                }
                developer.setSkills(skills);
            }
        }
        if (updatedValues.containsKey("linkedInURL")) {
            developer.setLinkedInURL(asString(updatedValues.get("linkedInURL")));
        }
        if (updatedValues.containsKey("githubInURL")) {
            developer.setGithubInURL(asString(updatedValues.get("githubInURL")));
        }
        if (updatedValues.containsKey("yearsOfExperience")) {
            Object experience = updatedValues.get("yearsOfExperience");
            if (experience == null) {
                developer.setYearsOfExperience(null);
            } else {
                developer.setYearsOfExperience(Double.valueOf(experience.toString()));
            }
        }

        return developerRepository.save(developer);
    }

    private String asString(Object value) {
        return value == null ? null : value.toString();
    }
}
