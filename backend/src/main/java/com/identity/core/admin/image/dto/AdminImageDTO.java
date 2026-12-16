package com.identity.core.admin.image.dto;

import java.time.LocalDateTime;

public record AdminImageDTO(String id, String filepath, LocalDateTime uploadDate) { }
