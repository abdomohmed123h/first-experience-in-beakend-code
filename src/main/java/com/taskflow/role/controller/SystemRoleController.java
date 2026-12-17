package com.taskflow.role.controller;

import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import com.taskflow.role.dto.response.SystemRoleResponse;
import com.taskflow.role.service.SystemRoleService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system-roles")
public class SystemRoleController {

    private final SystemRoleService systemRoleService;
    private final AuthenticatedActorResolver actorResolver;

    public SystemRoleController(
            SystemRoleService systemRoleService,
            AuthenticatedActorResolver actorResolver
    ) {
        this.systemRoleService = systemRoleService;
        this.actorResolver = actorResolver;
    }

    @GetMapping
    public PageResponse<SystemRoleResponse> listRoles(
            @PageableDefault(size = 20, sort = "id") Pageable pageable,
            Authentication authentication
    ) {
        return systemRoleService.listRoles(pageable, actorResolver.requireUserId(authentication));
    }
}
