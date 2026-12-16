package com.identity.core.admin.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.identity.app.logging.LogExecutionTime;
import com.identity.app.utils.EmailUtils;
import com.identity.core.user.version.UserVersionService;
import com.identity.persistence.user.Role;
import com.identity.persistence.user.User;
import com.identity.persistence.user.UserRepository;

@Service
@LogExecutionTime
@RequiredArgsConstructor
public class AdminUserService {
    private final UserRepository userRepository;
    private final UserVersionService userVersionService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public boolean createIfAbsent(String username, String email, String password) {
        User existingUser = userRepository.findByUsername(username).orElse(null);
        if (existingUser != null) {
            if (existingUser.getRole() != Role.ADMIN) {
                throw new IllegalStateException("Username already exists");
            }

            return false;
        }

        String normalizedEmail = EmailUtils.normalize(email);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalStateException("Email already exists");
        }

        User newUser = userRepository.save(User.builder()
                .username(username)
                .email(normalizedEmail)
                .password(passwordEncoder.encode(password))
                .role(Role.ADMIN)
                .build()
        );

        userVersionService.createInitialVersion(newUser);
        return true;
    }
}
