package com.taskflow.team.controller;

import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import com.taskflow.team.dto.request.AddTeamMemberRequest;
import com.taskflow.team.dto.request.ChangeTeamMemberRoleRequest;
import com.taskflow.team.dto.response.TeamMemberResponse;
import com.taskflow.team.service.TeamMemberService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teams/{teamId}/members")
public class TeamMemberController {

    private final TeamMemberService memberService;
    private final AuthenticatedActorResolver actorResolver;

    public TeamMemberController(
            TeamMemberService memberService,
            AuthenticatedActorResolver actorResolver
    ) {
        this.memberService = memberService;
        this.actorResolver = actorResolver;
    }

    @GetMapping
    public PageResponse<TeamMemberResponse> listMembers(
            @PathVariable Long teamId,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return memberService.listMembers(
                teamId, pageable, actorResolver.requireUserId(authentication)
        );
    }

    @PostMapping
    public ResponseEntity<TeamMemberResponse> addMember(
            @PathVariable Long teamId,
            @Valid @RequestBody AddTeamMemberRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memberService.addMember(
                        teamId, request, actorResolver.requireUserId(authentication)
                ));
    }

    @PatchMapping("/{userId}/role")
    public TeamMemberResponse changeRole(
            @PathVariable Long teamId,
            @PathVariable Long userId,
            @Valid @RequestBody ChangeTeamMemberRoleRequest request,
            Authentication authentication
    ) {
        return memberService.changeMemberRole(
                teamId, userId, request, actorResolver.requireUserId(authentication)
        );
    }

    @PutMapping("/leader/{newLeaderUserId}")
    public TeamMemberResponse replaceLeader(
            @PathVariable Long teamId,
            @PathVariable Long newLeaderUserId,
            Authentication authentication
    ) {
        return memberService.replaceTeamLeader(
                teamId, newLeaderUserId, actorResolver.requireUserId(authentication)
        );
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long teamId,
            @PathVariable Long userId,
            Authentication authentication
    ) {
        memberService.removeMember(teamId, userId, actorResolver.requireUserId(authentication));
        return ResponseEntity.noContent().build();
    }
}
