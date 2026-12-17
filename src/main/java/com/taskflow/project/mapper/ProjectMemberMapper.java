package com.taskflow.project.mapper;

import com.taskflow.project.dto.response.ProjectMemberResponse;
import com.taskflow.project.entity.ProjectMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Mapping userDisplayName needs the linked user to be loaded before mapping.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProjectMemberMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userDisplayName", source = "user.displayName")
    ProjectMemberResponse toResponse(ProjectMember projectMember);
}
