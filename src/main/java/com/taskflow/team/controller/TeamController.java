package com.taskflow.team.controller;

import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import com.taskflow.team.dto.request.CreateTeamRequest;
import com.taskflow.team.dto.request.UpdateTeamRequest;
import com.taskflow.team.dto.response.TeamResponse;
import com.taskflow.team.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TeamController {

    private final TeamService teamService;
    private final AuthenticatedActorResolver actorResolver;

    public TeamController(TeamService teamService, AuthenticatedActorResolver actorResolver) {
        this.teamService = teamService;
        this.actorResolver = actorResolver;
    }

    @PostMapping("/api/projects/{projectId}/teams")
    public ResponseEntity<TeamResponse> createTeam(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateTeamRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(teamService.createTeam(
                        projectId, request, actorResolver.requireUserId(authentication)
                ));
    }

    @GetMapping("/api/teams/{teamId}")
    public TeamResponse getTeam(@PathVariable Long teamId, Authentication authentication) {
        return teamService.getTeam(teamId, actorResolver.requireUserId(authentication));
    }

    @GetMapping("/api/projects/{projectId}/teams")
    public PageResponse<TeamResponse> listProjectTeams(
            @PathVariable Long projectId,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return teamService.listProjectTeams(
                projectId, pageable, actorResolver.requireUserId(authentication)
        );
    }

    @GetMapping("/api/teams/led-by-me")
    public PageResponse<TeamResponse> listMyLedTeams(
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return teamService.listMyLedTeams(pageable, actorResolver.requireUserId(authentication));
    }

    @PutMapping("/api/teams/{teamId}")
    public TeamResponse updateTeam(
            @PathVariable Long teamId,
            @Valid @RequestBody UpdateTeamRequest request,
            Authentication authentication
    ) {
        return teamService.updateTeam(teamId, request, actorResolver.requireUserId(authentication));
    }

    @PostMapping("/api/teams/{teamId}/activate")
    public TeamResponse activateTeam(@PathVariable Long teamId, Authentication authentication) {
        return teamService.activateTeam(teamId, actorResolver.requireUserId(authentication));
    }
}
