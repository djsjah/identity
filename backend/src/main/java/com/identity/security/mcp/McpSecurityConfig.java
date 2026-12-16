package com.identity.security.mcp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

import com.identity.core.auth.session.SessionService;
import com.identity.infrastructure.mcp.config.McpProperties;
import com.identity.persistence.user.Role;

@Configuration(proxyBeanMethods = false)
public class McpSecurityConfig {
    private static final int MCP_SECURITY_ORDER = 1;

    @Bean
    @Order(MCP_SECURITY_ORDER)
    public SecurityFilterChain mcpSecurityFilterChain(
            HttpSecurity http,
            SessionService sessionService,
            McpProperties properties
    ) throws Exception {
        return http
                .securityMatcher(properties.userEndpoint(), properties.adminEndpoint())
                .csrf(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(
                                (request, response, ex) ->
                                        McpBearerAuthentication.reject(response)
                        )
                        .accessDeniedHandler(
                                (request, response, ex) ->
                                        response.setStatus(HttpStatus.FORBIDDEN.value())
                        )
                )
                .authorizeHttpRequests(request -> request
                        .requestMatchers(properties.adminEndpoint())
                        .hasAuthority(Role.ADMIN.name())

                        .requestMatchers(properties.userEndpoint())
                        .access((authentication, context) ->
                                new AuthorizationDecision(
                                        authentication.get() instanceof AnonymousAuthenticationToken ||
                                                authentication.get().getAuthorities()
                                                        .stream()
                                                        .anyMatch(authority ->
                                                                Role.USER.name().equals(authority.getAuthority())
                                                        )
                                )
                        )

                        .anyRequest().denyAll()
                )
                .addFilterBefore(
                        new McpSessionAuthenticationFilter(sessionService),
                        AnonymousAuthenticationFilter.class
                )
                .addFilterBefore(new McpRequestValidationFilter(properties), McpSessionAuthenticationFilter.class)
                .build();
    }
}
