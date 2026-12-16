package com.identity.core.admin.verification.dto;

import java.time.LocalDateTime;

import com.identity.core.admin.image.dto.AdminImageDTO;
import com.identity.persistence.user.Role;

public record VerificationHistoryDetailsDTO(
        String id,
        AdminImageDTO image,
        VerificationUserDTO user,
        UserSnapshot userAtVerification,
        String modelVersion,
        LocalDateTime verificationDate,
        String result
) {
    public record UserSnapshot(Role role, String email) { }
}
