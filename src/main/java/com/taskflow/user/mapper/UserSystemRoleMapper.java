package com.taskflow.user.mapper;

import com.taskflow.user.dto.response.UserSystemRoleResponse;
import com.taskflow.user.entity.UserSystemRole;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Mapping roleName requires the linked role to be loaded before mapping.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserSystemRoleMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "roleId", source = "role.id")
    @Mapping(target = "roleName", source = "role.name")
    UserSystemRoleResponse toResponse(UserSystemRole userSystemRole);
}
