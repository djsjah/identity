package com.identity.core.admin.verification.dto;

import java.time.LocalDateTime;

import com.identity.core.admin.image.dto.AdminImageDTO;

public record VerificationHistoryDTO(
        String id,
        AdminImageDTO image,
        VerificationUserDTO user,
        String modelVersion,
        LocalDateTime verificationDate,
        String result
) { }
