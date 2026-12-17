package com.taskflow.team.mapper;

import com.taskflow.team.dto.response.TeamResponse;
import com.taskflow.team.entity.Team;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TeamMapper {

    @Mapping(target = "projectId", source = "project.id")
    TeamResponse toResponse(Team team);
}
