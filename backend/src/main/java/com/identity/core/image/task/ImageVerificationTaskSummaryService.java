package com.identity.core.image.task;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.identity.core.image.task.dto.ImageVerificationRecentDTO;
import com.identity.core.image.task.dto.ImageVerificationSummaryDTO;
import com.identity.core.image.task.dto.ImageVerificationTaskCountDTO;
import com.identity.infrastructure.ml.PredictionClass;
import com.identity.persistence.verification.task.VerificationTask;
import com.identity.persistence.verification.task.VerificationTaskSummaryRepository;

@Service
@RequiredArgsConstructor
public class ImageVerificationTaskSummaryService {
    private final VerificationTaskSummaryRepository taskSummaryRepository;

    @Transactional(readOnly = true)
    public List<ImageVerificationRecentDTO> getRecent(long userId, int limit) {
        return taskSummaryRepository
                .findRecentByUserId(userId, PageRequest.ofSize(limit))
                .stream()
                .map(ImageVerificationTaskSummaryService::toRecentVerification)
                .toList();
    }

    @Transactional(readOnly = true)
    public ImageVerificationSummaryDTO getSummary(long userId, LocalDate from, LocalDate to) {
        List<ImageVerificationTaskCountDTO> counts = taskSummaryRepository.countByStatusAndClass(
                userId,
                from.atStartOfDay(),
                to.plusDays(1).atStartOfDay()
        );

        long pendingCount = 0;
        long processingCount = 0;
        long completedCount = 0;
        long failedCount = 0;
        long realCount = 0;
        long fakeCount = 0;

        for (ImageVerificationTaskCountDTO count : counts) {
            switch (count.status()) {
                case PENDING -> pendingCount += count.count();
                case PROCESSING -> processingCount += count.count();
                case FAILED -> failedCount += count.count();
                case COMPLETED -> {
                    completedCount += count.count();
                    if (Objects.equals(count.predictedClass(), PredictionClass.REAL.getCode())) {
                        realCount += count.count();
                    }
                    else if (Objects.equals(count.predictedClass(), PredictionClass.FAKE.getCode())) {
                        fakeCount += count.count();
                    }
                }
            }
        }

        long unknownCount = completedCount - realCount - fakeCount;
        long totalCount = pendingCount + processingCount + completedCount + failedCount;

        return new ImageVerificationSummaryDTO(
                totalCount,
                pendingCount,
                processingCount,
                completedCount,
                failedCount,
                realCount,
                fakeCount,
                unknownCount,
                from,
                to
        );
    }

    private static ImageVerificationRecentDTO toRecentVerification(VerificationTask task) {
        return new ImageVerificationRecentDTO(
                task.getImageId(),
                task.getCreatedAt(),
                task.getFinishedAt(),
                task.getStatus(),
                task.getClassDescription(),
                task.getFakeProbability(),
                task.getErrorCode()
        );
    }
}
