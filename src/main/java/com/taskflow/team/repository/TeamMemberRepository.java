package com.taskflow.team.repository;

import com.taskflow.team.entity.TeamMember;
import com.taskflow.team.enums.TeamMemberRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    @EntityGraph(attributePaths = "user")
    Page<TeamMember> findAllByTeam_Id(Long teamId, Pageable pageable);

    Optional<TeamMember> findByTeam_IdAndUser_Id(Long teamId, Long userId);

    Optional<TeamMember> findByTeam_IdAndRole(Long teamId, TeamMemberRole role);

    boolean existsByTeam_IdAndUser_Id(Long teamId, Long userId);

    boolean existsByTeam_IdAndUser_IdAndRole(Long teamId, Long userId, TeamMemberRole role);

    boolean existsByProject_IdAndUser_Id(Long projectId, Long userId);

    long countByTeam_IdAndRole(Long teamId, TeamMemberRole role);
}
