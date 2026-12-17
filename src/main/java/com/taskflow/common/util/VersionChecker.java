package com.taskflow.common.util;

import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.Objects;

public final class VersionChecker {

    private VersionChecker() {
    }

    public static void check(Class<?> entityType, Object id, Long requestedVersion, Long currentVersion) {
        if (!Objects.equals(requestedVersion, currentVersion)) {
            throw new ObjectOptimisticLockingFailureException(entityType, id);
        }
    }
}
