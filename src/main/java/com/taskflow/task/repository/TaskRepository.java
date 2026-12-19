package com.taskflow.task.repository;

import com.taskflow.task.entity.Task;
import com.taskflow.task.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Override
    @EntityGraph(attributePaths = "assignedUser")
    Optional<Task> findById(Long id);

    @EntityGraph(attributePaths = "assignedUser")
    Page<Task> findAllByProject_IdAndStatus(Long projectId, TaskStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "assignedUser")
    Page<Task> findAllByTeam_IdAndStatus(Long teamId, TaskStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "assignedUser")
    Page<Task> findAllByAssignedUser_Id(Long userId, Pageable pageable);

    boolean existsByTeam_Id(Long teamId);

    boolean existsByTeam_IdAndAssignedUser_Id(Long teamId, Long userId);

    boolean existsByProject_IdAndAssignedUser_Id(Long projectId, Long userId);

    boolean existsByProject_IdAndStatusIn(Long projectId, Collection<TaskStatus> statuses);
}
