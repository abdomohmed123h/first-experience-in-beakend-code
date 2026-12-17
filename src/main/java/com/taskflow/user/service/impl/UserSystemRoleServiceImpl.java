package com.taskflow.user.service.impl;

import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.exception.BusinessRuleException;
import com.taskflow.common.exception.DuplicateResourceException;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.role.entity.SystemRole;
import com.taskflow.role.repository.SystemRoleRepository;
import com.taskflow.user.dto.response.UserSystemRoleResponse;
import com.taskflow.user.entity.User;
import com.taskflow.user.entity.UserSystemRole;
import com.taskflow.user.mapper.UserSystemRoleMapper;
import com.taskflow.user.repository.UserRepository;
import com.taskflow.user.repository.UserSystemRoleRepository;
import com.taskflow.user.service.UserSystemRoleService;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserSystemRoleServiceImpl implements UserSystemRoleService {

    private static final String SYSTEM_ADMIN = "SYSTEM_ADMIN";

    private final UserRepository userRepository;
    private final SystemRoleRepository systemRoleRepository;
    private final UserSystemRoleRepository userSystemRoleRepository;
    private final UserSystemRoleMapper userSystemRoleMapper;
    private final AccessPolicy accessPolicy;

    public UserSystemRoleServiceImpl(
            UserRepository userRepository,
            SystemRoleRepository systemRoleRepository,
            UserSystemRoleRepository userSystemRoleRepository,
            UserSystemRoleMapper userSystemRoleMapper,
            AccessPolicy accessPolicy
    ) {
        this.userRepository = userRepository;
        this.systemRoleRepository = systemRoleRepository;
        this.userSystemRoleRepository = userSystemRoleRepository;
        this.userSystemRoleMapper = userSystemRoleMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public List<UserSystemRoleResponse> listRolesForUser(Long userId, Long actingUserId) {
        accessPolicy.requireSelfOrSystemAdmin(actingUserId, userId, "view", "user roles");
        findUser(userId);
        return userSystemRoleRepository.findAllByUser_Id(userId).stream()
                .map(userSystemRoleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserSystemRoleResponse assignRole(Long userId, Long roleId, Long actingUserId) {
        accessPolicy.requireSystemAdmin(actingUserId, "assign", "system roles");
        User user = findUser(userId);
        SystemRole role = findRole(roleId);
        if (userSystemRoleRepository.existsByUser_IdAndRole_Id(userId, roleId)) {
            throw new DuplicateResourceException("User already has this system role.");
        }

        UserSystemRole assignment = new UserSystemRole(user, role);
        return userSystemRoleMapper.toResponse(userSystemRoleRepository.saveAndFlush(assignment));
    }

    @Override
    @Transactional
    public void removeRole(Long userId, Long roleId, Long actingUserId) {
        accessPolicy.requireSystemAdmin(actingUserId, "remove", "system roles");
        User user = findUser(userId);
        SystemRole role = findRole(roleId);
        UserSystemRole assignment = userSystemRoleRepository.findByUser_IdAndRole_Id(userId, roleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User system role not found: userId=" + userId + ", roleId=" + roleId
                ));

        if (user.isEnabled() && SYSTEM_ADMIN.equals(role.getName())) {
            lockSystemAdminRole();
            if (userSystemRoleRepository.countByRole_NameAndUser_EnabledTrue(SYSTEM_ADMIN) <= 1) {
                throw new BusinessRuleException(
                        "Cannot remove the SYSTEM_ADMIN role from the last enabled SYSTEM_ADMIN."
                );
            }
        }
        userSystemRoleRepository.delete(assignment);
        userSystemRoleRepository.flush();
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: id=" + userId));
    }

    private SystemRole findRole(Long roleId) {
        return systemRoleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("System role not found: id=" + roleId));
    }

    private void lockSystemAdminRole() {
        systemRoleRepository.findByNameForUpdate(SYSTEM_ADMIN)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "System role not found: name=" + SYSTEM_ADMIN
                ));
    }
}
