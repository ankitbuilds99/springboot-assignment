package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("select distinct p from Project p join p.techStack s where lower(s.name) = lower(:skill)")
    List<Project> findBySkill(@Param("skill") String skill);

    List<Project> findByOwnerDeveloperId(Long developerId);
}
