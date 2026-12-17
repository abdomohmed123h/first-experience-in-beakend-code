package com.taskflow.role.repository;

import com.taskflow.role.entity.SystemRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SystemRoleRepository extends JpaRepository<SystemRole, Long> {

    Optional<SystemRole> findByName(String name);

    boolean existsByName(String name);
}
