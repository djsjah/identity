package com.identity.core.admin.report.verification.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record VerificationHistoryReportDTO(
        long realCount,
        long fakeCount,
        long unknownCount,
        LocalDate from,
        LocalDate to,
        LocalDateTime generatedAt,
        List<VerificationHistoryReportRowDTO> rows
) {
    public VerificationHistoryReportDTO {
        rows = List.copyOf(rows);
    }

    public int totalCount() { return rows.size(); }
}
