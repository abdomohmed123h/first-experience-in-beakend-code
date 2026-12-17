package com.taskflow.skill.repository;

import com.taskflow.skill.entity.UserSkill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {

    Page<UserSkill> findAllByUser_Id(Long userId, Pageable pageable);

    Optional<UserSkill> findByUser_IdAndSkill_Id(Long userId, Long skillId);
}
