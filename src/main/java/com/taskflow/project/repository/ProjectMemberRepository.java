package com.taskflow.project.repository;

import com.taskflow.project.entity.ProjectMember;
import com.taskflow.project.enums.ProjectMemberRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    @EntityGraph(attributePaths = "user")
    Page<ProjectMember> findAllByProject_Id(Long projectId, Pageable pageable);

    Optional<ProjectMember> findByProject_IdAndUser_Id(Long projectId, Long userId);

    boolean existsByProject_IdAndUser_Id(Long projectId, Long userId);

    boolean existsByProject_IdAndUser_IdAndRole(
            Long projectId,
            Long userId,
            ProjectMemberRole role
    );

    long countByProject_IdAndRole(Long projectId, ProjectMemberRole role);
}
