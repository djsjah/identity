package com.identity.infrastructure.monitoring.micrometer;

import java.time.Duration;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import com.identity.core.image.port.ImageVerificationMetrics;
import com.identity.core.image.task.lifecycle.ImageVerificationFailure;

public final class MicrometerImageVerificationMetrics implements ImageVerificationMetrics {
    private static final String VERIFICATION_DURATION_METRIC = "identity.image.verification.duration";
    private static final String VERIFICATION_FAILED_METRIC = "identity.image.verification.failed";

    private static final String FAILURE_REASON_TAG = "reason";

    private final MeterRegistry meterRegistry;
    private final Timer verificationTimer;

    public MicrometerImageVerificationMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.verificationTimer = Timer.builder(VERIFICATION_DURATION_METRIC)
                .description("Time from image registration to completed verification")
                .register(meterRegistry);

        for (ImageVerificationFailure failure : ImageVerificationFailure.values()) {
            meterRegistry.counter(VERIFICATION_FAILED_METRIC, FAILURE_REASON_TAG, failure.name());
        }
    }

    @Override
    public void recordCompleted(Duration totalDuration) { verificationTimer.record(totalDuration); }

    @Override
    public void recordFailed(int count, ImageVerificationFailure failure) {
        if (count <= 0) return;
        meterRegistry.counter(VERIFICATION_FAILED_METRIC, FAILURE_REASON_TAG, failure.name()).increment(count);
    }
}
