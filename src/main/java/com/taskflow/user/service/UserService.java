package com.taskflow.user.service;

import com.taskflow.user.dto.request.CreateUserRequest;
import com.taskflow.user.dto.request.UpdateUserProfileRequest;
import com.taskflow.user.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

import com.taskflow.common.response.PageResponse;

public interface UserService {

    UserResponse createUser(CreateUserRequest request, Long actingUserId);

    UserResponse getUser(Long userId, Long actingUserId);

    PageResponse<UserResponse> listUsers(Pageable pageable, Long actingUserId);

    UserResponse updateProfile(Long userId, UpdateUserProfileRequest request, Long actingUserId);

    void disableUser(Long userId, Long actingUserId);

    void enableUser(Long userId, Long actingUserId);
}
