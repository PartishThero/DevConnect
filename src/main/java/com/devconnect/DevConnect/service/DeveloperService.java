package com.devconnect.DevConnect.service;
import com.devconnect.DevConnect.model.Developer;
import java.util.*;
@SuppressWarnings("unused")

public interface DeveloperService {
    public List<Developer> getAllDevelopers(); //Returns all developers present in the developer store.

    public Developer getDeveloperById(Long developerId);

    public List<Developer> getaDeveloperBySkill(String skill);

    public Developer addDeveloper(Developer nweDeveloper);

    public Developer replacDeveloper(Long developerId, Developer nweDeveloper);
}