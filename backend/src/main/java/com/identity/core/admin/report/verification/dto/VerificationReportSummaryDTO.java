package com.identity.core.admin.report.verification.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record VerificationReportSummaryDTO(
        long totalCount,
        long realCount,
        long fakeCount,
        long unknownCount,
        LocalDate from,
        LocalDate to,
        LocalDateTime generatedAt
) { }
