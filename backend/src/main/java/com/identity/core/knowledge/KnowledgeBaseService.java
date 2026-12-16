package com.identity.core.knowledge;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.web.servlet.MultipartProperties;
import org.springframework.stereotype.Service;

import com.identity.core.image.validation.ImageUploadConstraints;

@Service
@RequiredArgsConstructor
public class KnowledgeBaseService {
    private static final char CYRILLIC_YO = 'ё';
    private static final char CYRILLIC_E = 'е';

    private final KnowledgeBaseProperties properties;
    private final MultipartProperties multipartProperties;

    public record KnowledgeArticleDTO(String id, String title, String content) { }

    public record SystemCapabilitiesDTO(
            long maxFileSizeBytes,
            long maxImagePixels,
            boolean authenticationRequired,
            List<String> supportedContentTypes,
            List<String> supportedLanguages
    ) { }

    private record SearchMatch(long score, KnowledgeBaseProperties.Article article) { }

    public List<KnowledgeArticleDTO> search(int limit, String query) {
        return properties.articles()
                .stream()
                .map(article -> new SearchMatch(calculateScore(normalize(query), article), article))
                .filter(match -> match.score() > 0)
                .sorted(Comparator.comparingLong(SearchMatch::score).reversed())
                .limit(limit)
                .map(SearchMatch::article)
                .map(article -> new KnowledgeArticleDTO(article.id(), article.title(), article.content()))
                .toList();
    }

    public SystemCapabilitiesDTO getCapabilities() {
        return new SystemCapabilitiesDTO(
                multipartProperties.getMaxFileSize().toBytes(),
                ImageUploadConstraints.MAX_PIXELS,
                true,
                ImageUploadConstraints.supportedContentTypes(),
                List.copyOf(properties.supportedLanguages())
        );
    }

    private static long calculateScore(String normalizedQuery, KnowledgeBaseProperties.Article article) {
        return article.keywords()
                .stream()
                .map(KnowledgeBaseService::normalize)
                .distinct()
                .filter(normalizedQuery::contains)
                .count();
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).replace(CYRILLIC_YO, CYRILLIC_E).strip();
    }
}
