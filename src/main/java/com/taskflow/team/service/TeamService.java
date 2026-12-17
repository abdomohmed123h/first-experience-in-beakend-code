package com.taskflow.team.service;

import com.taskflow.common.response.PageResponse;
import com.taskflow.team.dto.request.CreateTeamRequest;
import com.taskflow.team.dto.request.UpdateTeamRequest;
import com.taskflow.team.dto.response.TeamResponse;
import org.springframework.data.domain.Pageable;

public interface TeamService {

    TeamResponse createTeam(Long projectId, CreateTeamRequest request, Long actingUserId);

    TeamResponse getTeam(Long teamId, Long actingUserId);

    PageResponse<TeamResponse> listProjectTeams(Long projectId, Pageable pageable, Long actingUserId);

    PageResponse<TeamResponse> listMyLedTeams(Pageable pageable, Long actingUserId);

    TeamResponse updateTeam(Long teamId, UpdateTeamRequest request, Long actingUserId);

    TeamResponse activateTeam(Long teamId, Long actingUserId);
}
