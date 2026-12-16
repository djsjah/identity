package com.identity.security.mcp;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.identity.core.auth.session.SessionService;
import com.identity.persistence.user.User;

@RequiredArgsConstructor
class McpSessionAuthenticationFilter extends OncePerRequestFilter {
    private final SessionService sessionService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain
    ) throws ServletException, IOException {
        List<String> authorizationHeaders = Collections.list(request.getHeaders(HttpHeaders.AUTHORIZATION));

        if (authorizationHeaders.isEmpty()) {
            chain.doFilter(request, response);
            return;
        }
        if (authorizationHeaders.size() != 1) {
            McpBearerAuthentication.reject(response);
            return;
        }

        String sessionToken = McpBearerAuthentication.extractToken(authorizationHeaders.get(0));
        if (sessionToken == null) {
            McpBearerAuthentication.reject(response);
            return;
        }

        User user = sessionService.findUser(sessionToken).orElse(null);
        if (user == null) {
            McpBearerAuthentication.reject(response);
            return;
        }

        authenticate(user);
        chain.doFilter(request, response);
    }

    private static void authenticate(User user) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities())
        );

        SecurityContextHolder.setContext(context);
    }
}
