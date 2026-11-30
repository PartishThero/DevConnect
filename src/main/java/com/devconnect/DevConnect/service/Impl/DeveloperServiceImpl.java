package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final Map<Long, Developer> developers = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developers.values());
    }

    @Override
    public Developer getDeveloperById(Long developerId) {
        return developers.get(developerId);
    }

    @Override
    public List<Developer> getaDeveloperBySkill(String skill) {
        List<Developer> developersWithSkill = new ArrayList<>();
        for (Developer developer : developers.values()) {
            if (developer.getSkills() != null && developer.getSkills().contains(skill)) {
                developersWithSkill.add(developer);
            }
        }
        return developersWithSkill;
    }

    @Override
    public Developer addDeveloper(Developer newDeveloper) {
        for (Developer existingDeveloper : developers.values()) {
            if (newDeveloper.getEmail() != null
                    && newDeveloper.getEmail().equals(existingDeveloper.getEmail())
                    || newDeveloper.getPhoneNumber() != null
                    && newDeveloper.getPhoneNumber().equals(existingDeveloper.getPhoneNumber())) {
                return null;
            }
        }

        newDeveloper.setId(idCounter.getAndIncrement());
        developers.put(newDeveloper.getId(), newDeveloper);
        return newDeveloper;
    }

    @Override
    public Developer replacDeveloper(Long developerId, Developer newDeveloper) {
        if (!developers.containsKey(developerId)) {
            return null;
        }

        newDeveloper.setId(developerId);
        developers.put(developerId, newDeveloper);
        return newDeveloper;
    }

    @Override
    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        Developer developer = developers.get(developerId);
        if (developer == null || updatedValues == null) {
            return null;
        }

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
                List<String> skills = new ArrayList<>();
                for (Object skill : (List<?>) skillsValue) {
                    if (skill != null) {
                        skills.add(skill.toString());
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

        return developer;
    }

    private String asString(Object value) {
        return value == null ? null : value.toString();
    }
}