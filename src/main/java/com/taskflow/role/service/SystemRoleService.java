package com.taskflow.role.service;

import com.taskflow.common.response.PageResponse;
import com.taskflow.role.dto.response.SystemRoleResponse;
import org.springframework.data.domain.Pageable;

public interface SystemRoleService {

    PageResponse<SystemRoleResponse> listRoles(Pageable pageable, Long actingUserId);
}
