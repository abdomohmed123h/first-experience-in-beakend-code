package com.taskflow.project.controller;

import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import com.taskflow.project.dto.request.SetProjectRequiredSkillRequest;
import com.taskflow.project.dto.response.ProjectRequiredSkillResponse;
import com.taskflow.project.service.ProjectRequiredSkillService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects/{projectId}/required-skills")
public class ProjectRequiredSkillController {

    private final ProjectRequiredSkillService requiredSkillService;
    private final AuthenticatedActorResolver actorResolver;

    public ProjectRequiredSkillController(
            ProjectRequiredSkillService requiredSkillService,
            AuthenticatedActorResolver actorResolver
    ) {
        this.requiredSkillService = requiredSkillService;
        this.actorResolver = actorResolver;
    }

    @GetMapping
    public PageResponse<ProjectRequiredSkillResponse> listRequiredSkills(
            @PathVariable Long projectId,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return requiredSkillService.listRequiredSkills(
                projectId, pageable, actorResolver.requireUserId(authentication)
        );
    }

    @PutMapping("/{skillId}")
    public ProjectRequiredSkillResponse setRequiredSkill(
            @PathVariable Long projectId,
            @PathVariable Long skillId,
            @Valid @RequestBody SetProjectRequiredSkillRequest request,
            Authentication authentication
    ) {
        return requiredSkillService.setRequiredSkill(
                projectId, skillId, request, actorResolver.requireUserId(authentication)
        );
    }

    @DeleteMapping("/{skillId}")
    public ResponseEntity<Void> removeRequiredSkill(
            @PathVariable Long projectId,
            @PathVariable Long skillId,
            Authentication authentication
    ) {
        requiredSkillService.removeRequiredSkill(
                projectId, skillId, actorResolver.requireUserId(authentication)
        );
        return ResponseEntity.noContent().build();
    }
}
