package com.identity.core.model.version.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.identity.core.model.version.ModelVersionConstraints;

public record ModelVersionDTO(
        @JsonProperty("version")
        @NotBlank
        @Size(max = ModelVersionConstraints.VERSION_MAX_LENGTH)
        String version,

        @JsonProperty("feature_version")
        @NotBlank
        @Size(max = ModelVersionConstraints.FEATURE_VERSION_MAX_LENGTH)
        String featureVersion,

        @JsonProperty("dataset_version")
        @NotBlank
        @Size(max = ModelVersionConstraints.DATASET_VERSION_MAX_LENGTH)
        String datasetVersion
) { }
