package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
@SuppressWarnings("unused")

@Service
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    // In Memory Storage
    // ConcurrentHashMap - Thread safe hashmap - safe for concurrent requests.
    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public List<Developer> getAllDevelopers() {
        List<Developer> allDevelopers = developerRepository.findAll();
        return allDevelopers;
    }

    @Override
    public Developer getDeveloperByID(Long developerId) { //Try and Catch as the jpa function says that it will provide with a entityNotFoundExecption if none is found. 
        try {
            Developer developer = developerRepository.getReferenceById(developerId);   
            return developer;
        } catch (EntityNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        List<Developer> DeveloperWithSkills = developerRepository.findDevelopersBySkill(skill);
        return DeveloperWithSkills;
    }

    @Override
    public Developer addDeveloper(Developer newDeveloper) {
        if (developerRepository.findByEmail(newDeveloper.getEmail()).isPresent() ||  developerRepository.findByPhoneNumber(newDeveloper.getPhoneNumber()).isPresent()){
            return null;
        }
        newDeveloper.setDeveloperId(idCounter.getAndIncrement());
        developerStore.put(newDeveloper.getDeveloperId(), newDeveloper);
        return newDeveloper;
    }

    @Override
    public Developer replaceDeveloper(Long developerId, Developer newDeveloper) {
        if (!developerStore.containsKey(developerId)) {
            return null;
        }

        newDeveloper.setDeveloperId(developerId);
        developerStore.put(developerId, newDeveloper);
        return newDeveloper;
    }

    @Override
    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        Developer developer = developerStore.get(developerId);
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