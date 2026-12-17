package com.taskflow.project.controller;

import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import com.taskflow.project.dto.request.AddProjectMemberRequest;
import com.taskflow.project.dto.request.ChangeProjectMemberRoleRequest;
import com.taskflow.project.dto.response.ProjectMemberResponse;
import com.taskflow.project.service.ProjectMemberService;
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
@RequestMapping("/api/projects/{projectId}/members")
public class ProjectMemberController {

    private final ProjectMemberService memberService;
    private final AuthenticatedActorResolver actorResolver;

    public ProjectMemberController(
            ProjectMemberService memberService,
            AuthenticatedActorResolver actorResolver
    ) {
        this.memberService = memberService;
        this.actorResolver = actorResolver;
    }

    @GetMapping
    public PageResponse<ProjectMemberResponse> listMembers(
            @PathVariable Long projectId,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return memberService.listMembers(
                projectId, pageable, actorResolver.requireUserId(authentication)
        );
    }

    @PostMapping
    public ResponseEntity<ProjectMemberResponse> addMember(
            @PathVariable Long projectId,
            @Valid @RequestBody AddProjectMemberRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memberService.addMember(
                        projectId, request, actorResolver.requireUserId(authentication)
                ));
    }

    @PatchMapping("/{userId}/role")
    public ProjectMemberResponse changeRole(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            @Valid @RequestBody ChangeProjectMemberRoleRequest request,
            Authentication authentication
    ) {
        return memberService.changeMemberRole(
                projectId, userId, request, actorResolver.requireUserId(authentication)
        );
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            Authentication authentication
    ) {
        memberService.removeMember(projectId, userId, actorResolver.requireUserId(authentication));
        return ResponseEntity.noContent().build();
    }
}
