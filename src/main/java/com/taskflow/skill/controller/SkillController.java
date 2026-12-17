package com.taskflow.skill.controller;

import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import com.taskflow.skill.dto.request.CreateSkillRequest;
import com.taskflow.skill.dto.request.SetUserSkillRequest;
import com.taskflow.skill.dto.request.UpdateSkillRequest;
import com.taskflow.skill.dto.response.SkillResponse;
import com.taskflow.skill.dto.response.UserSkillResponse;
import com.taskflow.skill.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SkillController {

    private final SkillService skillService;
    private final AuthenticatedActorResolver actorResolver;

    public SkillController(SkillService skillService, AuthenticatedActorResolver actorResolver) {
        this.skillService = skillService;
        this.actorResolver = actorResolver;
    }

    @PostMapping("/api/skills")
    public ResponseEntity<SkillResponse> createSkill(
            @Valid @RequestBody CreateSkillRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(skillService.createSkill(request, actorResolver.requireUserId(authentication)));
    }

    @PutMapping("/api/skills/{skillId}")
    public SkillResponse updateSkill(
            @PathVariable Long skillId,
            @Valid @RequestBody UpdateSkillRequest request,
            Authentication authentication
    ) {
        return skillService.updateSkill(
                skillId, request, actorResolver.requireUserId(authentication)
        );
    }

    @GetMapping("/api/skills/{skillId}")
    public SkillResponse getSkill(@PathVariable Long skillId, Authentication authentication) {
        return skillService.getSkill(skillId, actorResolver.requireUserId(authentication));
    }

    @GetMapping("/api/skills")
    public PageResponse<SkillResponse> listSkills(
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return skillService.listSkills(pageable, actorResolver.requireUserId(authentication));
    }

    @PutMapping("/api/users/{userId}/skills/{skillId}")
    public UserSkillResponse setUserSkill(
            @PathVariable Long userId,
            @PathVariable Long skillId,
            @Valid @RequestBody SetUserSkillRequest request,
            Authentication authentication
    ) {
        return skillService.setUserSkill(
                userId, skillId, request, actorResolver.requireUserId(authentication)
        );
    }

    @DeleteMapping("/api/users/{userId}/skills/{skillId}")
    public ResponseEntity<Void> removeUserSkill(
            @PathVariable Long userId,
            @PathVariable Long skillId,
            Authentication authentication
    ) {
        skillService.removeUserSkill(userId, skillId, actorResolver.requireUserId(authentication));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/users/{userId}/skills")
    public PageResponse<UserSkillResponse> listUserSkills(
            @PathVariable Long userId,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return skillService.listUserSkills(
                userId, pageable, actorResolver.requireUserId(authentication)
        );
    }
}
