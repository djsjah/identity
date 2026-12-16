package com.identity.persistence.verification.task;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.identity.core.image.task.dto.ImageVerificationTaskCountDTO;

public interface VerificationTaskSummaryRepository extends Repository<VerificationTask, String> {
    @Query("""
            SELECT t
            FROM VerificationTask t
            WHERE t.userId = :userId
            ORDER BY t.createdAt DESC, t.imageId DESC
            """)
    List<VerificationTask> findRecentByUserId(@Param("userId") long userId, Pageable pageable);

    @Query("""
            SELECT new com.identity.core.image.task.dto.ImageVerificationTaskCountDTO(
                COUNT(t),
                t.status,
                t.predictedClass
            )
            FROM VerificationTask t
            WHERE t.userId = :userId
              AND t.createdAt >= :startDate
              AND t.createdAt < :endDateExclusive
            GROUP BY t.status, t.predictedClass
            """)
    List<ImageVerificationTaskCountDTO> countByStatusAndClass(
            @Param("userId") long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDateExclusive") LocalDateTime endDateExclusive
    );
}
