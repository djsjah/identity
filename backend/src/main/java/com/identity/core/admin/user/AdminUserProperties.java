package com.identity.core.admin.user;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.lang.NonNull;

@ConfigurationProperties(prefix = "app.admin.user")
public record AdminUserProperties(
        boolean initializationEnabled,
        String username,
        String email,
        String password
) {
    @Override
    @NonNull
    public String toString() { return "AdminUserProperties[initializationEnabled=" + initializationEnabled + "]"; }
}
