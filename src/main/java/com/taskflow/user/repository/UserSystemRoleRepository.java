package com.taskflow.user.repository;

import com.taskflow.user.entity.UserSystemRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserSystemRoleRepository extends JpaRepository<UserSystemRole, Long> {

    Optional<UserSystemRole> findByUser_IdAndRole_Id(Long userId, Long roleId);

    boolean existsByUser_IdAndRole_Id(Long userId, Long roleId);

    boolean existsByUser_IdAndRole_Name(Long userId, String roleName);

    boolean existsByRole_Id(Long roleId);

    long countByRole_NameAndUser_EnabledTrue(String roleName);

    @EntityGraph(attributePaths = "role")
    List<UserSystemRole> findAllByUser_Id(Long userId);
}
