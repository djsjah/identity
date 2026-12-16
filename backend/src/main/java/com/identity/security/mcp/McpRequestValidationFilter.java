package com.identity.security.mcp;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import com.identity.infrastructure.mcp.config.McpProperties;

@RequiredArgsConstructor
class McpRequestValidationFilter extends OncePerRequestFilter {
    private static final String MEDIA_TYPE_SEPARATOR = ";";

    private final McpProperties properties;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain
    ) throws ServletException, IOException {
        response.setHeader(HttpHeaders.CACHE_CONTROL, CacheControl.noStore().getHeaderValue());

        if (request.getHeader(HttpHeaders.ORIGIN) != null) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return;
        }
        if (!HttpMethod.POST.matches(request.getMethod())) {
            response.setHeader(HttpHeaders.ALLOW, HttpMethod.POST.name());
            response.setStatus(HttpStatus.METHOD_NOT_ALLOWED.value());
            return;
        }
        if (!isJsonRequest(request)) {
            response.setStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value());
            return;
        }
        if (request.getHeader(HttpHeaders.CONTENT_ENCODING) != null) {
            response.setStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value());
            return;
        }
        if (request.getContentLengthLong() < 0 || request.getHeader(HttpHeaders.TRANSFER_ENCODING) != null) {
            response.setStatus(HttpStatus.LENGTH_REQUIRED.value());
            return;
        }
        if (request.getContentLengthLong() > properties.maxRequestSize().toBytes()) {
            response.setStatus(HttpStatus.PAYLOAD_TOO_LARGE.value());
            return;
        }

        chain.doFilter(request, response);
    }

    private static boolean isJsonRequest(HttpServletRequest request) {
        if (request.getContentType() == null) return false;
        return MediaType.APPLICATION_JSON_VALUE.equalsIgnoreCase(
                request.getContentType().split(MEDIA_TYPE_SEPARATOR, 2)[0].strip()
        );
    }
}
