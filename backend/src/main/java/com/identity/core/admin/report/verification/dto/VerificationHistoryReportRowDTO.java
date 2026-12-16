package com.identity.core.admin.report.verification.dto;

import java.time.LocalDateTime;

public record VerificationHistoryReportRowDTO(
        String id,
        Long userId,
        LocalDateTime verificationDate,
        String modelVersion,
        String result
) { }
