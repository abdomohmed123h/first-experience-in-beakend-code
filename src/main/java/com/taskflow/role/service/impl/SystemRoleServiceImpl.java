package com.taskflow.role.service.impl;

import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.response.PageResponse;
import com.taskflow.role.dto.response.SystemRoleResponse;
import com.taskflow.role.mapper.SystemRoleMapper;
import com.taskflow.role.repository.SystemRoleRepository;
import com.taskflow.role.service.SystemRoleService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SystemRoleServiceImpl implements SystemRoleService {

    private final SystemRoleRepository systemRoleRepository;
    private final SystemRoleMapper systemRoleMapper;
    private final AccessPolicy accessPolicy;

    public SystemRoleServiceImpl(
            SystemRoleRepository systemRoleRepository,
            SystemRoleMapper systemRoleMapper,
            AccessPolicy accessPolicy
    ) {
        this.systemRoleRepository = systemRoleRepository;
        this.systemRoleMapper = systemRoleMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public PageResponse<SystemRoleResponse> listRoles(Pageable pageable, Long actingUserId) {
        accessPolicy.requireEnabledActor(actingUserId, "list", "system roles");
        return PageResponse.from(systemRoleRepository.findAll(pageable).map(systemRoleMapper::toResponse));
    }
}
