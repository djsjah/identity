package com.identity.infrastructure.ml;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.identity.core.model.version.dto.ModelVersionDTO;
import com.identity.core.model.version.port.ModelVersionProvider;
import com.identity.infrastructure.ml.config.MlProperties;

@Component
@Validated
@RequiredArgsConstructor
public class MlModelVersionClient implements ModelVersionProvider {
    private final RestTemplate restTemplate;
    private final MlProperties properties;

    @Override
    @Valid
    public ModelVersionDTO getCurrentModelVersion() {
        ModelVersionDTO modelVersion = restTemplate.getForObject(properties.infoUrl(), ModelVersionDTO.class);
        if (modelVersion == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "ML service returned empty model metadata");
        }

        return modelVersion;
    }
}
