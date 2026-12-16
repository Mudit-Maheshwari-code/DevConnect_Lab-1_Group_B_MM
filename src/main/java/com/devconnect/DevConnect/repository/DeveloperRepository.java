package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DeveloperRepository provides all database operations for Developer entities.
 */
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByLinkedInURL(String linkedInURL);

    boolean existsByGithubInURL(String githubInURL);

    boolean existsByEmailIgnoreCaseAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    boolean existsByLinkedInURLAndDeveloperIdNot(String linkedInURL, Long developerId);

    boolean existsByGithubInURLAndDeveloperIdNot(String githubInURL, Long developerId);

    /**
     * Custom JPQL query for skill-based search against the Developer-Skill relationship.
     * Uses DISTINCT to avoid duplicate developer rows when joining the skills collection.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skillName);
}
