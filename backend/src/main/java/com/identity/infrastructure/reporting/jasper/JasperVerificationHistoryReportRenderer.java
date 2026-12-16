package com.identity.infrastructure.reporting.jasper;

import java.time.format.DateTimeFormatter;
import java.util.*;

import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;

import com.identity.core.admin.report.verification.dto.VerificationHistoryReportDTO;
import com.identity.core.admin.report.verification.dto.VerificationHistoryReportRowDTO;
import com.identity.core.admin.report.verification.port.VerificationHistoryReportRenderer;

@RequiredArgsConstructor
public class JasperVerificationHistoryReportRenderer implements VerificationHistoryReportRenderer {
    private static final String UNKNOWN_MODEL_VERSION = "—";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(
            "dd.MM.uuuu", Locale.ROOT
    );

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(
            "dd.MM.uuuu HH:mm:ss", Locale.ROOT
    );

    private final JasperReport reportTemplate;

    @Override
    public byte[] renderPdf(VerificationHistoryReportDTO report) {
        try {
            return JasperExportManager.exportReportToPdf(JasperFillManager.fillReport(
                    reportTemplate,
                    createParameters(report),
                    new JRMapCollectionDataSource(
                            report.rows()
                                    .stream()
                                    .<Map<String, ?>>map(this::toMap)
                                    .toList()
                    )
            ));
        }
        catch (JRException ex) {
            throw new IllegalStateException("Verification history report generation failed", ex);
        }
    }

    private Map<String, Object> createParameters(VerificationHistoryReportDTO report) {
        Map<String, Object> parameters = new HashMap<>();

        parameters.put("periodFrom", DATE_FORMATTER.format(report.from()));
        parameters.put("periodTo", DATE_FORMATTER.format(report.to()));
        parameters.put("generatedAt", DATE_TIME_FORMATTER.format(report.generatedAt()));

        parameters.put("totalCount", report.totalCount());
        parameters.put("realCount", report.realCount());
        parameters.put("fakeCount", report.fakeCount());
        parameters.put("unknownCount", report.unknownCount());

        return parameters;
    }

    private Map<String, ?> toMap(VerificationHistoryReportRowDTO reportRow) {
        return Map.of(
                "id", reportRow.id(),
                "verificationDate", DATE_TIME_FORMATTER.format(reportRow.verificationDate()),
                "userId", reportRow.userId(),
                "modelVersion", Objects.toString(reportRow.modelVersion(), UNKNOWN_MODEL_VERSION),
                "result", reportRow.result()
        );
    }
}
