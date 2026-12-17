package com.taskflow.role.mapper;

import com.taskflow.role.dto.response.SystemRoleResponse;
import com.taskflow.role.entity.SystemRole;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SystemRoleMapper {

    SystemRoleResponse toResponse(SystemRole systemRole);
}
