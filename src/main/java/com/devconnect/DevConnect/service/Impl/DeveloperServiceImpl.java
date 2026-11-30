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
    public List<Developer> getaDeveloperBySkill(String skill) { // Note: matches typo in your interface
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
        // Check Duplicates
        for (Developer existingDeveloper : developers.values()) {
            if (existingDeveloper.getEmail().equals(newDeveloper.getEmail()) ||
                existingDeveloper.getPhoneNumber().equals(newDeveloper.getPhoneNumber())) {
                return null; // Or throw a custom DuplicateDeveloperException
            }
        }

        newDeveloper.setId(idCounter.getAndIncrement());
        developers.put(newDeveloper.getId(), newDeveloper);
        return newDeveloper;
    }

    @Override
    public Developer replacDeveloper(Long developerId, Developer newDeveloper) { // Note: matches typo in your interface
        if (!developers.containsKey(developerId)) {
            return null;
        }

        newDeveloper.setId(developerId);
        developers.put(developerId, newDeveloper);
        return newDeveloper;
    }
}