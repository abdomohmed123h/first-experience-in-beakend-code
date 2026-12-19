package com.taskflow.config;

import com.taskflow.common.util.EmailNormalizer;
import com.taskflow.user.entity.User;
import com.taskflow.user.entity.UserSystemRole;
import com.taskflow.user.repository.UserRepository;
import com.taskflow.user.repository.UserSystemRoleRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskflowUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserSystemRoleRepository userSystemRoleRepository;

    public TaskflowUserDetailsService(
            UserRepository userRepository,
            UserSystemRoleRepository userSystemRoleRepository
    ) {
        this.userRepository = userRepository;
        this.userSystemRoleRepository = userSystemRoleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.isBlank()) {
            throw new UsernameNotFoundException("Invalid email or password.");
        }

        User user = userRepository.findByEmail(EmailNormalizer.normalize(username))
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password."));
        List<String> authorities = userSystemRoleRepository.findAllByUser_Id(user.getId())
                .stream()
                .map(UserSystemRole::getRole)
                .map(role -> "ROLE_" + role.getName())
                .toList();

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(authorities.toArray(String[]::new))
                .disabled(!user.isEnabled())
                .build();
    }
}
