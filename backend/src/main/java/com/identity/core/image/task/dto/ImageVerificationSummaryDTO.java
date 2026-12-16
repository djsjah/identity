package com.identity.core.image.task.dto;

import java.time.LocalDate;

public record ImageVerificationSummaryDTO(
        long totalCount,
        long pendingCount,
        long processingCount,
        long completedCount,
        long failedCount,
        long realCount,
        long fakeCount,
        long unknownCount,
        LocalDate from,
        LocalDate to
) { }
