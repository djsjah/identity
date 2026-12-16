package com.identity.core.image.task.dto;

import com.identity.core.image.task.lifecycle.ImageVerificationTaskStatus;

public record ImageVerificationTaskCountDTO(long count, ImageVerificationTaskStatus status, Integer predictedClass) { }
