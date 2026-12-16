package com.identity.core.image.task.dto;

import java.time.LocalDateTime;

import com.identity.core.image.task.lifecycle.ImageVerificationFailure;
import com.identity.core.image.task.lifecycle.ImageVerificationTaskStatus;

public record ImageVerificationRecentDTO(
        String imageId,
        LocalDateTime createdAt,
        LocalDateTime finishedAt,
        ImageVerificationTaskStatus status,
        String classDescription,
        Double fakeProbability,
        ImageVerificationFailure error
) { }
