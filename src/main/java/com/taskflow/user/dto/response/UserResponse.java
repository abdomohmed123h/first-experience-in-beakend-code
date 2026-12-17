package com.taskflow.user.dto.response;

import java.time.OffsetDateTime;

public record UserResponse(
        Long id,
        String email,
        String displayName,
        boolean enabled,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Long version
) {
}
