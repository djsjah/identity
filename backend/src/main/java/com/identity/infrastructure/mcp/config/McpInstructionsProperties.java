package com.identity.infrastructure.mcp.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.mcp.instructions")
public record McpInstructionsProperties(
        @NotBlank String userServer,
        @NotBlank String adminServer,
        @Valid @NotNull Tools tools,
        @Valid @NotNull Arguments arguments
) {
    public record Tools(
            @NotBlank String searchKnowledgeBase,
            @NotBlank String getSystemCapabilities,
            @NotBlank String getMyRecentVerifications,
            @NotBlank String getVerificationContext,
            @NotBlank String getMyVerificationSummary,
            @NotBlank String getVerificationReportData
    ) { }

    public record Arguments(
            @NotBlank String query,
            @NotBlank String limit,
            @NotBlank String imageId,
            @NotBlank String from,
            @NotBlank String to
    ) { }
}
