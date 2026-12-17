package com.taskflow.team.service;

import com.taskflow.common.response.PageResponse;
import com.taskflow.team.dto.request.AddTeamMemberRequest;
import com.taskflow.team.dto.request.ChangeTeamMemberRoleRequest;
import com.taskflow.team.dto.response.TeamMemberResponse;
import org.springframework.data.domain.Pageable;

public interface TeamMemberService {

    PageResponse<TeamMemberResponse> listMembers(Long teamId, Pageable pageable, Long actingUserId);

    TeamMemberResponse addMember(Long teamId, AddTeamMemberRequest request, Long actingUserId);

    TeamMemberResponse changeMemberRole(
            Long teamId,
            Long userId,
            ChangeTeamMemberRoleRequest request,
            Long actingUserId
    );

    TeamMemberResponse replaceTeamLeader(Long teamId, Long newLeaderUserId, Long actingUserId);

    void removeMember(Long teamId, Long userId, Long actingUserId);
}
