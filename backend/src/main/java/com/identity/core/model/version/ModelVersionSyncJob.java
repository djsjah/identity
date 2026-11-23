package com.identity.core.model.version;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.identity.core.model.version.port.ModelVersionProvider;

@Component
@RequiredArgsConstructor
public class ModelVersionSyncJob {
    private final ModelVersionProvider versionProvider;
    private final ModelVersionService versionService;

    @Scheduled(
            initialDelayString = "${app.ml.sync.initial-delay}",
            fixedDelayString = "${app.ml.sync.interval}"
    )
    public void synchronize() { versionService.synchronize(versionProvider.getCurrentModelVersion()); }
}
