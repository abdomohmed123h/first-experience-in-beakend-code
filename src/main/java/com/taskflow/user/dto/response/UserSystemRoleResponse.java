package com.taskflow.user.dto.response;

import java.time.OffsetDateTime;

public record UserSystemRoleResponse(
        Long id,
        Long userId,
        Long roleId,
        String roleName,
        OffsetDateTime createdAt
) {
}
