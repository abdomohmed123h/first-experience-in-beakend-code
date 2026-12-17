package com.taskflow.user.controller;

import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import com.taskflow.user.dto.request.CreateUserRequest;
import com.taskflow.user.dto.request.UpdateUserProfileRequest;
import com.taskflow.user.dto.response.UserResponse;
import com.taskflow.user.service.UserService;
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
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AuthenticatedActorResolver actorResolver;

    public UserController(UserService userService, AuthenticatedActorResolver actorResolver) {
        this.userService = userService;
        this.actorResolver = actorResolver;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createUser(request, actorResolver.requireUserId(authentication)));
    }

    @GetMapping("/{userId}")
    public UserResponse getUser(@PathVariable Long userId, Authentication authentication) {
        return userService.getUser(userId, actorResolver.requireUserId(authentication));
    }

    @GetMapping
    public PageResponse<UserResponse> listUsers(
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return userService.listUsers(pageable, actorResolver.requireUserId(authentication));
    }

    @PutMapping("/{userId}/profile")
    public UserResponse updateProfile(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserProfileRequest request,
            Authentication authentication
    ) {
        return userService.updateProfile(
                userId, request, actorResolver.requireUserId(authentication)
        );
    }

    @PostMapping("/{userId}/disable")
    public ResponseEntity<Void> disableUser(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        userService.disableUser(userId, actorResolver.requireUserId(authentication));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{userId}/enable")
    public ResponseEntity<Void> enableUser(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        userService.enableUser(userId, actorResolver.requireUserId(authentication));
        return ResponseEntity.noContent().build();
    }
}
