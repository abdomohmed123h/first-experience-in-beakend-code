package com.taskflow.task.repository;

import com.taskflow.task.entity.Task;
import com.taskflow.task.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findAllByProject_IdAndStatus(Long projectId, TaskStatus status, Pageable pageable);

    Page<Task> findAllByTeam_IdAndStatus(Long teamId, TaskStatus status, Pageable pageable);

    Page<Task> findAllByAssignedUser_Id(Long userId, Pageable pageable);

    boolean existsByTeam_Id(Long teamId);

    boolean existsByTeam_IdAndAssignedUser_Id(Long teamId, Long userId);
}
