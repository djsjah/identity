package com.identity.core.admin.report.verification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.identity.app.logging.LogExecutionTime;
import com.identity.app.utils.UtcDateTimes;
import com.identity.core.admin.report.config.AdminReportingProperties;
import com.identity.core.admin.report.dto.AdminReportFileDTO;
import com.identity.core.admin.report.verification.dto.VerificationHistoryReportDTO;
import com.identity.core.admin.report.verification.dto.VerificationHistoryReportRowDTO;
import com.identity.core.admin.report.verification.dto.VerificationReportSummaryDTO;
import com.identity.core.admin.report.verification.port.VerificationHistoryReportRenderer;
import com.identity.persistence.verification.history.VerificationHistoryReportRepository;

@Service
@LogExecutionTime
@RequiredArgsConstructor
public class VerificationHistoryReportService {
    private static final String FILE_NAME_FORMAT = "verification-history_%s_%s.pdf";
    private static final String REAL_RESULT_PREFIX = "class_description: Real,";
    private static final String FAKE_RESULT_PREFIX = "class_description: Fake,";

    private final VerificationHistoryReportRepository reportRepository;
    private final VerificationHistoryReportRenderer reportRenderer;
    private final AdminReportingProperties properties;

    public AdminReportFileDTO generatePdf(LocalDate from, LocalDate to) {
        return new AdminReportFileDTO(
                FILE_NAME_FORMAT.formatted(from, to),
                reportRenderer.renderPdf(prepareReport(from, to))
        );
    }

    public VerificationReportSummaryDTO getSummary(LocalDate from, LocalDate to) {
        VerificationHistoryReportDTO report = prepareReport(from, to);
        return new VerificationReportSummaryDTO(
                report.totalCount(),
                report.realCount(),
                report.fakeCount(),
                report.unknownCount(),
                report.from(),
                report.to(),
                report.generatedAt()
        );
    }

    private VerificationHistoryReportDTO prepareReport(LocalDate from, LocalDate to) {
        LocalDateTime generatedAt = UtcDateTimes.nowMicros();
        validatePeriod(from, to, generatedAt.toLocalDate());

        List<VerificationHistoryReportRowDTO> reportRows = reportRepository.findForReport(
                from.atStartOfDay(),
                to.plusDays(1).atStartOfDay(),
                Pageable.ofSize(Math.addExact(properties.maxRows(), 1))
        );

        validateReportSize(reportRows.size());

        long realCount = reportRows.stream()
                .filter(row -> row.result().startsWith(REAL_RESULT_PREFIX))
                .count();

        long fakeCount = reportRows.stream()
                .filter(row -> row.result().startsWith(FAKE_RESULT_PREFIX))
                .count();

        return new VerificationHistoryReportDTO(
                realCount,
                fakeCount,
                reportRows.size() - realCount - fakeCount,
                from,
                to,
                generatedAt,
                reportRows
        );
    }

    private void validatePeriod(LocalDate from, LocalDate to, LocalDate currentDate) {
        if (from == null || to == null || from.getYear() < 1 || from.isAfter(to) || to.isAfter(currentDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid report date range");
        }
        if (ChronoUnit.DAYS.between(from, to) + 1 > properties.maxPeriodDays()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Report period must not exceed " + properties.maxPeriodDays() + " days"
            );
        }
    }

    private void validateReportSize(int rowCount) {
        if (rowCount > properties.maxRows()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Report contains too many entries. Maximum: " + properties.maxRows() + ". Select a shorter period"
            );
        }
    }
}
