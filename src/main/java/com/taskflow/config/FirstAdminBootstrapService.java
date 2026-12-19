package com.taskflow.config;

import com.taskflow.common.util.EmailNormalizer;
import com.taskflow.role.entity.SystemRole;
import com.taskflow.role.repository.SystemRoleRepository;
import com.taskflow.user.dto.request.CreateUserRequest;
import com.taskflow.user.entity.User;
import com.taskflow.user.entity.UserSystemRole;
import com.taskflow.user.repository.UserRepository;
import com.taskflow.user.repository.UserSystemRoleRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class FirstAdminBootstrapService {

    private static final String SYSTEM_ADMIN = "SYSTEM_ADMIN";

    private final UserRepository userRepository;
    private final UserSystemRoleRepository userSystemRoleRepository;
    private final SystemRoleRepository systemRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;

    public FirstAdminBootstrapService(
            UserRepository userRepository,
            UserSystemRoleRepository userSystemRoleRepository,
            SystemRoleRepository systemRoleRepository,
            PasswordEncoder passwordEncoder,
            Validator validator
    ) {
        this.userRepository = userRepository;
        this.userSystemRoleRepository = userSystemRoleRepository;
        this.systemRoleRepository = systemRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
    }

    @Transactional
    public boolean createFirstAdmin(String email, String rawPassword, String displayName) {
        SystemRole adminRole = systemRoleRepository.findByNameForUpdate(SYSTEM_ADMIN)
                .orElseThrow(() -> new IllegalStateException(
                        "SYSTEM_ADMIN role must be seeded before bootstrap."
                ));
        if (userSystemRoleRepository.countByRole_NameAndUser_EnabledTrue(SYSTEM_ADMIN) > 0) {
            return false;
        }

        validateConfiguration(email, rawPassword, displayName);
        String normalizedEmail = EmailNormalizer.normalize(email);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException(
                    "Bootstrap email already belongs to a user, but no enabled SYSTEM_ADMIN exists."
            );
        }

        User admin = userRepository.saveAndFlush(new User(
                normalizedEmail,
                passwordEncoder.encode(rawPassword),
                displayName.trim()
        ));
        userSystemRoleRepository.saveAndFlush(new UserSystemRole(admin, adminRole));
        return true;
    }

    private void validateConfiguration(String email, String password, String displayName) {
        if (email == null || email.isBlank()) {
            throw new IllegalStateException(
                    "Set TASKFLOW_BOOTSTRAP_ADMIN_EMAIL and TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD "
                            + "to create the first SYSTEM_ADMIN."
            );
        }
        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(
                new CreateUserRequest(email, password, displayName)
        );
        if (!violations.isEmpty()) {
            String validationMessages = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .distinct()
                    .sorted()
                    .reduce((first, second) -> first + "; " + second)
                    .orElse("Invalid bootstrap administrator configuration.");
            throw new IllegalStateException(
                    "Invalid initial SYSTEM_ADMIN environment values: " + validationMessages
            );
        }
    }
}
