package com.identity.infrastructure.ml.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.identity.core.model.version.dto.ModelVersionDTO;

public record PredictionResponseDTO(
        @JsonProperty(value = "class", required = true)
        Integer predictedClass,

        @JsonProperty(value = "fake_probability", required = true)
        Double fakeProbability,

        @JsonProperty(value = "class_description", required = true)
        String classDescription,

        @JsonProperty(value = "image_name", required = true)
        String imageName,

        @JsonProperty(value = "model_version", required = true)
        ModelVersionDTO modelVersion
) { }
