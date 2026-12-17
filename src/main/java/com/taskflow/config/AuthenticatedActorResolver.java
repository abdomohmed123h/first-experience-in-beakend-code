package com.taskflow.config;

import com.taskflow.common.util.EmailNormalizer;
import com.taskflow.user.entity.User;
import com.taskflow.user.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedActorResolver {

    private final UserRepository userRepository;

    public AuthenticatedActorResolver(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Long requireUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("Authentication is required.");
        }

        String authenticatedName = authentication.getName();
        if (authenticatedName == null || authenticatedName.isBlank()) {
            throw new AuthenticationCredentialsNotFoundException(
                    "Authenticated user identity is missing."
            );
        }

        String email = EmailNormalizer.normalize(authenticatedName);
        User actor = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException(
                        "Authenticated user was not found."
                ));
        return actor.getId();
    }
}
