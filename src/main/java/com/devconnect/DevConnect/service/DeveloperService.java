package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Developer;

import java.util.*;

public interface DeveloperService {
    List<Developer> getAllDevelopers();
    Developer getDeveloperById(Long developerId);
    List<Developer> getaDeveloperBySkill(String skill);
    Developer addDeveloper(Developer newDeveloper);
    Developer replacDeveloper(Long developerId, Developer newDeveloper);
    Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues);
}