package com.identity.persistence.model.version;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ModelVersionRepository extends JpaRepository<ModelVersion, Long> {
    Optional<ModelVersion> findByVersion(String version);

    Optional<ModelVersion> findByActiveTrue();

    @Modifying
    @Query(value = """
            INSERT INTO model_version (version, feature_version, dataset_version, created_at, is_active)
            VALUES (:version, :featureVersion, :datasetVersion, :createdAt, FALSE)
            ON CONFLICT (version) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("version") String version,
            @Param("featureVersion") String featureVersion,
            @Param("datasetVersion") String datasetVersion,
            @Param("createdAt") LocalDateTime createdAt
    );
}
