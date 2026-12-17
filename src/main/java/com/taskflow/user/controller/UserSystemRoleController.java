package com.taskflow.user.controller;

import com.taskflow.config.AuthenticatedActorResolver;
import com.taskflow.user.dto.response.UserSystemRoleResponse;
import com.taskflow.user.service.UserSystemRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/system-roles")
public class UserSystemRoleController {

    private final UserSystemRoleService userSystemRoleService;
    private final AuthenticatedActorResolver actorResolver;

    public UserSystemRoleController(
            UserSystemRoleService userSystemRoleService,
            AuthenticatedActorResolver actorResolver
    ) {
        this.userSystemRoleService = userSystemRoleService;
        this.actorResolver = actorResolver;
    }

    @GetMapping
    public List<UserSystemRoleResponse> listRoles(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        return userSystemRoleService.listRolesForUser(
                userId, actorResolver.requireUserId(authentication)
        );
    }

    @PutMapping("/{roleId}")
    public UserSystemRoleResponse assignRole(
            @PathVariable Long userId,
            @PathVariable Long roleId,
            Authentication authentication
    ) {
        return userSystemRoleService.assignRole(
                userId, roleId, actorResolver.requireUserId(authentication)
        );
    }

    @DeleteMapping("/{roleId}")
    public ResponseEntity<Void> removeRole(
            @PathVariable Long userId,
            @PathVariable Long roleId,
            Authentication authentication
    ) {
        userSystemRoleService.removeRole(
                userId, roleId, actorResolver.requireUserId(authentication)
        );
        return ResponseEntity.noContent().build();
    }
}
