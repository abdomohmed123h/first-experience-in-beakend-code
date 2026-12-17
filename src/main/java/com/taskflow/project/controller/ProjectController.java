package com.taskflow.project.controller;

import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import com.taskflow.project.dto.request.ChangeProjectStatusRequest;
import com.taskflow.project.dto.request.CreateProjectRequest;
import com.taskflow.project.dto.request.UpdateProjectRequest;
import com.taskflow.project.dto.response.ProjectResponse;
import com.taskflow.project.service.ProjectService;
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
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final AuthenticatedActorResolver actorResolver;

    public ProjectController(ProjectService projectService, AuthenticatedActorResolver actorResolver) {
        this.projectService = projectService;
        this.actorResolver = actorResolver;
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.createProject(request, actorResolver.requireUserId(authentication)));
    }

    @GetMapping("/{projectId}")
    public ProjectResponse getProject(
            @PathVariable Long projectId,
            Authentication authentication
    ) {
        return projectService.getProject(projectId, actorResolver.requireUserId(authentication));
    }

    @GetMapping
    public PageResponse<ProjectResponse> listMyProjects(
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return projectService.listMyProjects(pageable, actorResolver.requireUserId(authentication));
    }

    @PutMapping("/{projectId}")
    public ProjectResponse updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request,
            Authentication authentication
    ) {
        return projectService.updateProject(
                projectId, request, actorResolver.requireUserId(authentication)
        );
    }

    @PatchMapping("/{projectId}/status")
    public ProjectResponse changeStatus(
            @PathVariable Long projectId,
            @Valid @RequestBody ChangeProjectStatusRequest request,
            Authentication authentication
    ) {
        return projectService.changeProjectStatus(
                projectId, request, actorResolver.requireUserId(authentication)
        );
    }
}
