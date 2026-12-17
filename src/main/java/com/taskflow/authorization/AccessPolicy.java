package com.taskflow.authorization;

import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.exception.UnauthorizedOperationException;
import com.taskflow.user.entity.User;
import com.taskflow.user.repository.UserRepository;
import com.taskflow.user.repository.UserSystemRoleRepository;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AccessPolicy {

    private static final String SYSTEM_ADMIN = "SYSTEM_ADMIN";

    private final UserRepository userRepository;
    private final UserSystemRoleRepository userSystemRoleRepository;

    public AccessPolicy(
            UserRepository userRepository,
            UserSystemRoleRepository userSystemRoleRepository
    ) {
        this.userRepository = userRepository;
        this.userSystemRoleRepository = userSystemRoleRepository;
    }

    public User requireEnabledActor(Long actingUserId) {
        if (actingUserId == null) {
            throw new UnauthorizedOperationException("Not allowed to act on this resource.");
        }
        User actor = userRepository.findById(actingUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: id=" + actingUserId));
        if (!actor.isEnabled()) {
            throw new UnauthorizedOperationException("Not allowed to act on this resource.");
        }
        return actor;
    }

    public boolean isSystemAdmin(Long userId) {
        return hasSystemRole(userId, SYSTEM_ADMIN);
    }

    public boolean hasSystemRole(Long userId, String roleName) {
        return userSystemRoleRepository.existsByUser_IdAndRole_Name(userId, roleName);
    }

    public void requireSystemAdmin(Long actingUserId, String action, String resource) {
        requireEnabledActor(actingUserId);
        if (!isSystemAdmin(actingUserId)) {
            deny(action, resource);
        }
    }

    public void requireSelfOrSystemAdmin(
            Long actingUserId,
            Long subjectUserId,
            String action,
            String resource
    ) {
        requireEnabledActor(actingUserId);
        if (!Objects.equals(actingUserId, subjectUserId) && !isSystemAdmin(actingUserId)) {
            deny(action, resource);
        }
    }

    public void requireSelf(
            Long actingUserId,
            Long subjectUserId,
            String action,
            String resource
    ) {
        requireEnabledActor(actingUserId);
        if (!Objects.equals(actingUserId, subjectUserId)) {
            deny(action, resource);
        }
    }

    public void deny(String action, String resource) {
        throw new UnauthorizedOperationException(
                "Not allowed to " + action + " on " + resource + "."
        );
    }
}
