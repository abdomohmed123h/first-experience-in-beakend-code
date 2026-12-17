package com.taskflow.team.repository;

import com.taskflow.team.entity.Team;
import com.taskflow.team.enums.TeamMemberRole;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {

    Page<Team> findAllByProject_Id(Long projectId, Pageable pageable);

    boolean existsByProject_IdAndName(Long projectId, String name);

    boolean existsByProject_IdAndNameAndIdNot(Long projectId, String name, Long teamId);

    @Query(
            value = """
                    select distinct team
                    from Team team
                    join TeamMember teamMember on teamMember.team = team
                    where teamMember.user.id = :userId
                      and teamMember.role = :role
                    """,
            countQuery = """
                    select count(distinct team)
                    from Team team
                    join TeamMember teamMember on teamMember.team = team
                    where teamMember.user.id = :userId
                      and teamMember.role = :role
                    """
    )
    Page<Team> findAllByMemberUserIdAndMemberRole(
            @Param("userId") Long userId,
            @Param("role") TeamMemberRole role,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select team from Team team where team.id = :teamId")
    Optional<Team> findByIdForUpdate(@Param("teamId") Long teamId);
}
