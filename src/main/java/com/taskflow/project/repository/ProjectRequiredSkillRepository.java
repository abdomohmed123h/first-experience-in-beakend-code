package com.taskflow.project.repository;

import com.taskflow.project.entity.ProjectRequiredSkill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectRequiredSkillRepository extends JpaRepository<ProjectRequiredSkill, Long> {

    Page<ProjectRequiredSkill> findAllByProject_Id(Long projectId, Pageable pageable);

    Optional<ProjectRequiredSkill> findByProject_IdAndSkill_Id(Long projectId, Long skillId);
}
