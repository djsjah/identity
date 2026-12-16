package com.identity.core.admin.report.verification.port;

import com.identity.core.admin.report.verification.dto.VerificationHistoryReportDTO;

public interface VerificationHistoryReportRenderer {
    byte[] renderPdf(VerificationHistoryReportDTO reportDTO);
}
