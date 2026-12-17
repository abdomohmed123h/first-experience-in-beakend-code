package com.taskflow.task.mapper;

import com.taskflow.task.dto.response.TaskResponse;
import com.taskflow.task.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Mapping assignedUserDisplayName needs the assigned user to be loaded; IDs are mapped from relationships.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TaskMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "teamId", source = "team.id")
    @Mapping(target = "createdByUserId", source = "createdBy.id")
    @Mapping(target = "assignedUserId", source = "assignedUser.id")
    @Mapping(target = "assignedUserDisplayName", source = "assignedUser.displayName")
    TaskResponse toResponse(Task task);
}
