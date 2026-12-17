package com.taskflow.task.repository;

import com.taskflow.task.entity.TaskRequiredSkill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TaskRequiredSkillRepository extends JpaRepository<TaskRequiredSkill, Long> {

    Page<TaskRequiredSkill> findAllByTask_Id(Long taskId, Pageable pageable);

    Optional<TaskRequiredSkill> findByTask_IdAndSkill_Id(Long taskId, Long skillId);
}
