package com.identity.infrastructure.monitoring.micrometer;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

import com.identity.core.image.port.ImageVerificationMetrics;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(
        prefix = "app.monitoring",
        name = "provider",
        havingValue = "micrometer"
)
public class MicrometerMonitoringConfiguration {
    @Bean
    public ImageVerificationMetrics imageVerificationMetrics(MeterRegistry meterRegistry) {
        return new MicrometerImageVerificationMetrics(meterRegistry);
    }

    @Bean
    public MeterBinder imageUploadHttpMetrics() {
        return registry -> {
            HttpStatus[] statuses = {
                    HttpStatus.ACCEPTED,
                    HttpStatus.BAD_REQUEST,
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    HttpStatus.UNPROCESSABLE_ENTITY
            };

            for (HttpStatus status : statuses) {
                Timer.builder("http.server.requests")
                        .tags(
                                "method", "POST",
                                "uri", "/images/upload",
                                "status", Integer.toString(status.value()),
                                "outcome", status.is2xxSuccessful() ? "SUCCESS" : "CLIENT_ERROR",
                                "exception", "none",
                                "error", "none"
                        )
                        .register(registry);
            }
        };
    }
}
