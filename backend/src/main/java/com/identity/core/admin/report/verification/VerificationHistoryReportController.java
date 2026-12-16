package com.identity.core.admin.report.verification;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.identity.core.admin.report.dto.AdminReportFileDTO;
import com.identity.core.admin.report.verification.dto.VerificationHistoryReportRequestDTO;

@RestController
@RequestMapping("/admin/reports")
@RequiredArgsConstructor
@Tag(
        name = "Admin Reports",
        description = "Reporting API"
)
public class VerificationHistoryReportController {
    private final VerificationHistoryReportService reportService;

    @GetMapping(
            value = "/verification-history",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    @Operation(summary = "Generate verification history report")
    public ResponseEntity<byte[]> generatePdf(
            @RequestParam(defaultValue = "false") boolean download,
            @Valid @ModelAttribute VerificationHistoryReportRequestDTO requestDTO
    ) {
        AdminReportFileDTO reportFile = reportService.generatePdf(requestDTO.from(), requestDTO.to());
        ContentDisposition disposition = (
                download
                        ? ContentDisposition.attachment()
                        : ContentDisposition.inline()
        )
                .filename(reportFile.fileName())
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .cacheControl(CacheControl.noStore())
                .body(reportFile.content());
    }
}
