package com.identity.core.image.port;

import java.time.Duration;

import com.identity.core.image.task.lifecycle.ImageVerificationFailure;

public interface ImageVerificationMetrics {
    void recordCompleted(Duration totalDuration);

    void recordFailed(int count, ImageVerificationFailure failure);
}
