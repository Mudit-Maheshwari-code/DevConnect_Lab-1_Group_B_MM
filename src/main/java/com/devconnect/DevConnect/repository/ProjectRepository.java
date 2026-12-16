package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository providing JPA persistence and relationship queries for Project entities.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByOwnerDeveloperId(Long ownerId);

    List<Project> findByStatus(ProjectStatus status);

    boolean existsByTitleIgnoreCaseAndOwnerDeveloperId(String title, Long ownerId);

    /**
     * Finds distinct projects where either the project owner or an enrolled project member
     * possesses the requested skill (case-insensitive).
     */
    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.owner o
            LEFT JOIN o.skills os
            LEFT JOIN p.members m
            LEFT JOIN m.developer md
            LEFT JOIN md.skills ms
            WHERE LOWER(os.name) = LOWER(:skillName)
               OR LOWER(ms.name) = LOWER(:skillName)
            """)
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);

    /**
     * Finds distinct projects associated with a developer either as owner or as an enrolled member.
     */
    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.members m
            WHERE p.owner.developerId = :developerId
               OR m.developer.developerId = :developerId
            """)
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
