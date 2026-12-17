package com.taskflow.activity.mapper;

import com.taskflow.activity.dto.response.TaskActivityResponse;
import com.taskflow.activity.entity.TaskActivity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Mapping actorUserDisplayName requires the optional actor to be loaded when present.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TaskActivityMapper {

    @Mapping(target = "taskId", source = "task.id")
    @Mapping(target = "actorUserId", source = "actorUser.id")
    @Mapping(target = "actorUserDisplayName", source = "actorUser.displayName")
    TaskActivityResponse toResponse(TaskActivity taskActivity);
}
