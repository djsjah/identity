package com.identity.persistence.verification.history;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.identity.core.admin.report.verification.dto.VerificationHistoryReportRowDTO;

public interface VerificationHistoryReportRepository extends Repository<VerificationHistory, String> {
    @Query("""
            SELECT h.id,
                   h.user.id,
                   h.verificationDate,
                   mv.version,
                   h.result
            FROM VerificationHistory h
            LEFT JOIN h.modelVersion mv
            WHERE h.verificationDate >= :startDate AND h.verificationDate < :endDateExclusive
            ORDER BY h.verificationDate DESC, h.id DESC
            """)
    List<VerificationHistoryReportRowDTO> findForReport(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDateExclusive") LocalDateTime endDateExclusive,
            Pageable pageable
    );
}
