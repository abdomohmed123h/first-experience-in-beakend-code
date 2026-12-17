package com.taskflow.team.mapper;

import com.taskflow.team.dto.response.TeamMemberResponse;
import com.taskflow.team.entity.TeamMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Mapping userDisplayName needs the linked user to be loaded before mapping.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TeamMemberMapper {

    @Mapping(target = "teamId", source = "team.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userDisplayName", source = "user.displayName")
    TeamMemberResponse toResponse(TeamMember teamMember);
}
