package com.taskflow.project.repository;

import com.taskflow.project.entity.ProjectRequiredSkill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectRequiredSkillRepository extends JpaRepository<ProjectRequiredSkill, Long> {

    @EntityGraph(attributePaths = "skill")
    Page<ProjectRequiredSkill> findAllByProject_Id(Long projectId, Pageable pageable);

    @EntityGraph(attributePaths = "skill")
    Optional<ProjectRequiredSkill> findByProject_IdAndSkill_Id(Long projectId, Long skillId);
}
