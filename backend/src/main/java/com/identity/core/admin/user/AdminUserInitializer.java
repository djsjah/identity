package com.identity.core.admin.user;

import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.identity.core.auth.dto.SignUpRequestDTO;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.admin.user",
        name = "initialization-enabled",
        havingValue = "true"
)
public class AdminUserInitializer implements ApplicationRunner {
    private final AdminUserProperties properties;
    private final AdminUserService adminUserService;
    private final Validator validator;

    @Override
    public void run(ApplicationArguments args) {
        SignUpRequestDTO request = new SignUpRequestDTO(
                properties.username(),
                properties.email(),
                properties.password()
        );

        if (!validator.validate(request).isEmpty()) {
            throw new IllegalStateException("Invalid administrator credentials");
        }

        boolean created = adminUserService.createIfAbsent(
                request.username(),
                request.email(),
                request.password()
        );

        if (created) log.info("Administrator account successfully created");
        else log.info("Administrator account already exists");
    }
}
