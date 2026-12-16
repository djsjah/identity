package com.identity.security.mcp;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

final class McpBearerAuthentication {
    private static final String BEARER_SCHEME = "Bearer";
    private static final String BEARER_PREFIX = BEARER_SCHEME + " ";

    private McpBearerAuthentication() { }

    static String extractToken(String authorization) {
        if (!authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            return null;
        }

        return authorization.substring(BEARER_PREFIX.length());
    }

    static void reject(HttpServletResponse response) {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, BEARER_SCHEME);
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
    }
}
