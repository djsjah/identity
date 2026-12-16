package com.identity.core.admin.report.verification.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

public record VerificationHistoryReportRequestDTO(
        @NotNull
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate from,

        @NotNull
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate to
) {
    @AssertTrue(message = "Report start date must not be after end date")
    public boolean isPeriodValid() { return from == null || to == null || !from.isAfter(to); }
}
