package com.identity.core.admin.report.config;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.reporting")
public record AdminReportingProperties(@Positive int maxPeriodDays, @Positive int maxRows) { }
