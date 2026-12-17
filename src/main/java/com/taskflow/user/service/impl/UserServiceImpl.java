package com.taskflow.user.service.impl;

import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.exception.BusinessRuleException;
import com.taskflow.common.exception.DuplicateResourceException;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.response.PageResponse;
import com.taskflow.role.entity.SystemRole;
import com.taskflow.role.repository.SystemRoleRepository;
import com.taskflow.user.dto.request.CreateUserRequest;
import com.taskflow.user.dto.request.UpdateUserProfileRequest;
import com.taskflow.user.dto.response.UserResponse;
import com.taskflow.user.entity.User;
import com.taskflow.user.mapper.UserMapper;
import com.taskflow.user.repository.UserRepository;
import com.taskflow.user.repository.UserSystemRoleRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements com.taskflow.user.service.UserService {

    private static final String SYSTEM_ADMIN = "SYSTEM_ADMIN";

    private final UserRepository userRepository;
    private final UserSystemRoleRepository userSystemRoleRepository;
    private final SystemRoleRepository systemRoleRepository;
    private final UserMapper userMapper;
    private final AccessPolicy accessPolicy;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            UserSystemRoleRepository userSystemRoleRepository,
            SystemRoleRepository systemRoleRepository,
            UserMapper userMapper,
            AccessPolicy accessPolicy,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userSystemRoleRepository = userSystemRoleRepository;
        this.systemRoleRepository = systemRoleRepository;
        this.userMapper = userMapper;
        this.accessPolicy = accessPolicy;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request, Long actingUserId) {
        accessPolicy.requireSystemAdmin(actingUserId, "create", "users");
        String normalizedEmail = normalizeEmail(request.email());
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("User already exists.");
        }

        User user = new User(
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                request.displayName()
        );
        return userMapper.toResponse(userRepository.saveAndFlush(user));
    }

    @Override
    public UserResponse getUser(Long userId, Long actingUserId) {
        accessPolicy.requireSelfOrSystemAdmin(actingUserId, userId, "view", "user");
        return userMapper.toResponse(findUser(userId));
    }

    @Override
    public PageResponse<UserResponse> listUsers(Pageable pageable, Long actingUserId) {
        accessPolicy.requireSystemAdmin(actingUserId, "list", "users");
        return PageResponse.from(userRepository.findAll(pageable).map(userMapper::toResponse));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(
            Long userId,
            UpdateUserProfileRequest request,
            Long actingUserId
    ) {
        accessPolicy.requireSelfOrSystemAdmin(actingUserId, userId, "update", "user");
        User user = findUser(userId);
        checkVersion(User.class, userId, request.version(), user.getVersion());

        String normalizedEmail = normalizeEmail(request.email());
        userRepository.findByEmail(normalizedEmail)
                .filter(existing -> !Objects.equals(existing.getId(), user.getId()))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("User already exists.");
                });

        user.changeEmail(normalizedEmail);
        user.changeDisplayName(request.displayName());
        return userMapper.toResponse(userRepository.saveAndFlush(user));
    }

    @Override
    @Transactional
    public void disableUser(Long userId, Long actingUserId) {
        accessPolicy.requireSystemAdmin(actingUserId, "disable", "users");
        User user = findUser(userId);
        if (user.isEnabled() && userSystemRoleRepository.existsByUser_IdAndRole_Name(userId, SYSTEM_ADMIN)) {
            ensureNotLastEnabledSystemAdmin();
        }
        user.disable();
        userRepository.saveAndFlush(user);
    }

    @Override
    @Transactional
    public void enableUser(Long userId, Long actingUserId) {
        accessPolicy.requireSystemAdmin(actingUserId, "enable", "users");
        User user = findUser(userId);
        user.enable();
        userRepository.saveAndFlush(user);
    }

    private void ensureNotLastEnabledSystemAdmin() {
        lockSystemAdminRole();
        if (userSystemRoleRepository.countByRole_NameAndUser_EnabledTrue(SYSTEM_ADMIN) <= 1) {
            throw new BusinessRuleException("Cannot disable the last enabled SYSTEM_ADMIN.");
        }
    }

    private SystemRole lockSystemAdminRole() {
        return systemRoleRepository.findByNameForUpdate(SYSTEM_ADMIN)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "System role not found: name=" + SYSTEM_ADMIN
                ));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: id=" + userId));
    }

    private static void checkVersion(
            Class<?> entityType,
            Long id,
            Long requestedVersion,
            Long currentVersion
    ) {
        if (!Objects.equals(requestedVersion, currentVersion)) {
            throw new ObjectOptimisticLockingFailureException(entityType, id);
        }
    }

    private static String normalizeEmail(String email) {
        return Objects.requireNonNull(email, "email must not be null")
                .trim()
                .toLowerCase(Locale.ROOT);
    }
}
