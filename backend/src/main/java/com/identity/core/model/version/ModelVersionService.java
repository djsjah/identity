package com.identity.core.model.version;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.identity.app.utils.TransactionCallbacks;
import com.identity.app.utils.UtcDateTimes;
import com.identity.core.model.version.dto.ModelVersionDTO;
import com.identity.core.model.version.exception.ModelVersionConflictException;
import com.identity.persistence.model.version.ModelVersion;
import com.identity.persistence.model.version.ModelVersionRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModelVersionService {
    private final ModelVersionRepository versionRepository;

    @Transactional
    public ModelVersion register(ModelVersionDTO modelVersion) {
        boolean newVersionRegistered = versionRepository.insertIfAbsent(
                modelVersion.version(),
                modelVersion.featureVersion(),
                modelVersion.datasetVersion(),
                UtcDateTimes.nowMicros()
        ) == 1;

        ModelVersion registeredVersion = versionRepository.findByVersion(modelVersion.version())
                .orElseThrow(() -> new IllegalStateException("Registered ML model version not found"));

        validateVersion(registeredVersion, modelVersion);

        if (newVersionRegistered) {
            TransactionCallbacks.afterCommit(
                    () -> log.info("New ML model registered: version={}", modelVersion.version())
            );
        }

        return registeredVersion;
    }

    @Transactional
    public void synchronize(ModelVersionDTO modelVersion) {
        ModelVersion registeredVersion = register(modelVersion);
        ModelVersion activeVersion = versionRepository.findByActiveTrue().orElse(null);

        if (activeVersion != null && activeVersion.getVersion().equals(modelVersion.version())) return;

        if (activeVersion != null) {
            activeVersion.deactivate();
            versionRepository.flush();
        }

        registeredVersion.activate();
        TransactionCallbacks.afterCommit(
                () -> log.info("ML model activated: version={}", registeredVersion.getVersion())
        );
    }

    private static void validateVersion(ModelVersion registeredVersion, ModelVersionDTO modelVersion) {
        boolean featureVersionMatches = registeredVersion.getFeatureVersion().equals(modelVersion.featureVersion());
        boolean datasetVersionMatches = registeredVersion.getDatasetVersion().equals(modelVersion.datasetVersion());

        if (featureVersionMatches && datasetVersionMatches) return;
        throw new ModelVersionConflictException(modelVersion.version());
    }
}
