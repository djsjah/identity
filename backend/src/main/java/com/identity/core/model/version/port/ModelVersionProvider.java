package com.identity.core.model.version.port;

import com.identity.core.model.version.dto.ModelVersionDTO;

public interface ModelVersionProvider {
    ModelVersionDTO getCurrentModelVersion();
}
