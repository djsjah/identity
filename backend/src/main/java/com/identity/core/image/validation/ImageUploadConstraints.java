package com.identity.core.image.validation;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;

public final class ImageUploadConstraints {
    public static final long MAX_PIXELS = 25_000_000L;

    private static final Map<String, String> EXTENSIONS = Map.of(
            MediaType.IMAGE_JPEG_VALUE, ".jpg",
            MediaType.IMAGE_PNG_VALUE, ".png"
    );

    private ImageUploadConstraints() { }

    public static String extensionFor(String contentType) { return EXTENSIONS.get(contentType); }

    public static List<String> supportedContentTypes() {
        return EXTENSIONS.keySet()
                .stream()
                .sorted()
                .toList();
    }
}
