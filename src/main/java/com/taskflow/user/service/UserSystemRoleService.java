package com.taskflow.user.service;

import com.taskflow.user.dto.response.UserSystemRoleResponse;

import java.util.List;

public interface UserSystemRoleService {

    List<UserSystemRoleResponse> listRolesForUser(Long userId, Long actingUserId);

    UserSystemRoleResponse assignRole(Long userId, Long roleId, Long actingUserId);

    void removeRole(Long userId, Long roleId, Long actingUserId);
}
