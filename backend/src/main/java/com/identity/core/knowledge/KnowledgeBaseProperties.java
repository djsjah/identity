package com.identity.core.knowledge;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.support.knowledge")
public record KnowledgeBaseProperties(
        @NotEmpty List<@NotBlank String> supportedLanguages,
        @NotEmpty List<@Valid Article> articles
) {
    public record Article(
            @NotBlank String id,
            @NotBlank String title,
            @NotBlank String content,
            @NotEmpty List<@NotBlank String> keywords
    ) { }
}
