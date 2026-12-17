package com.taskflow.project.repository;

import com.taskflow.project.entity.Project;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query(
            value = """
                    select distinct project
                    from Project project
                    join ProjectMember projectMember on projectMember.project = project
                    where projectMember.user.id = :userId
                    """,
            countQuery = """
                    select count(distinct project)
                    from Project project
                    join ProjectMember projectMember on projectMember.project = project
                    where projectMember.user.id = :userId
                    """
    )
    Page<Project> findAllByMemberUserId(@Param("userId") Long userId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select project from Project project where project.id = :projectId")
    Optional<Project> findByIdForUpdate(@Param("projectId") Long projectId);
}
