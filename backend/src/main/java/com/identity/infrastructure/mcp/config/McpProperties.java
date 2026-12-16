package com.identity.infrastructure.mcp.config;

import java.time.Duration;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.mcp")
public record McpProperties(
        @Positive int maxRecentVerifications,
        @Positive int maxSummaryPeriodDays,
        @Positive int maxQueryLength,
        @Positive int maxKnowledgeResults,
        @NotBlank String name,
        @NotBlank String version,

        @NotBlank
        @Pattern(regexp = McpProperties.ENDPOINT_PATTERN)
        String userEndpoint,

        @NotBlank
        @Pattern(regexp = McpProperties.ENDPOINT_PATTERN)
        String adminEndpoint,

        @NotNull DataSize maxRequestSize,

        @NotNull
        @DurationMin(nanos = 1)
        Duration requestTimeout
) {
    private static final String ENDPOINT_PATTERN = "/mcp(?:/[a-z0-9-]+)*";

    @AssertTrue(message = "MCP endpoints must be different")
    public boolean isEndpointsDistinct() { return userEndpoint == null || !userEndpoint.equals(adminEndpoint); }

    @AssertTrue(message = "Maximum request size must be positive")
    public boolean isMaxRequestSizePositive() { return maxRequestSize == null || maxRequestSize.toBytes() > 0; }
}
