package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Projects a developer owns OR is a member of.
     * LEFT JOIN on members + DISTINCT, so a project is never returned twice.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findAllByDeveloperId(@Param("developerId") Long developerId);

    /**
     * Skill search: projects whose owner has the skill (case insensitive).
     * Project -> owner (Developer) -> skills
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.owner o JOIN o.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skill)")
    List<Project> findProjectsBySkill(@Param("skill") String skill);
}
