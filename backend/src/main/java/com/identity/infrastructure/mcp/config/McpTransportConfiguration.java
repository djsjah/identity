package com.identity.infrastructure.mcp.config;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.common.McpTransportContext;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.json.jackson2.JacksonMcpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpStatelessServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.server.McpStatelessSyncServer;
import io.modelcontextprotocol.server.transport.WebMvcStatelessServerTransport;
import io.modelcontextprotocol.spec.McpSchema.ServerCapabilities;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import com.identity.infrastructure.mcp.McpTools;
import com.identity.persistence.user.User;

@Configuration(proxyBeanMethods = false)
public class McpTransportConfiguration {
    private static final String USER_SERVER_SUFFIX = "-user";
    private static final String ADMIN_SERVER_SUFFIX = "-admin";

    @Bean
    public McpJsonMapper mcpJsonMapper(ObjectMapper objectMapper) { return new JacksonMcpJsonMapper(objectMapper); }

    @Bean
    public WebMvcStatelessServerTransport userMcpTransport(McpJsonMapper jsonMapper, McpProperties properties) {
        return createTransport(properties.userEndpoint(), jsonMapper);
    }

    @Bean
    public WebMvcStatelessServerTransport adminMcpTransport(McpJsonMapper jsonMapper, McpProperties properties) {
        return createTransport(properties.adminEndpoint(), jsonMapper);
    }

    @Bean(destroyMethod = "close")
    public McpStatelessSyncServer userMcpServer(
            @Qualifier("userMcpTransport") WebMvcStatelessServerTransport transport,
            McpJsonMapper jsonMapper,
            McpProperties properties,
            McpInstructionsProperties instructions,
            McpTools tools
    ) {
        return createServer(
                properties.name() + USER_SERVER_SUFFIX,
                instructions.userServer(),
                transport,
                jsonMapper,
                properties,
                tools.getUserTools()
        );
    }

    @Bean(destroyMethod = "close")
    public McpStatelessSyncServer adminMcpServer(
            @Qualifier("adminMcpTransport") WebMvcStatelessServerTransport transport,
            McpJsonMapper jsonMapper,
            McpProperties properties,
            McpInstructionsProperties instructions,
            McpTools tools
    ) {
        return createServer(
                properties.name() + ADMIN_SERVER_SUFFIX,
                instructions.adminServer(),
                transport,
                jsonMapper,
                properties,
                tools.getAdminTools()
        );
    }

    @Bean
    @DependsOn({ "userMcpServer", "adminMcpServer" })
    public RouterFunction<ServerResponse> mcpRouterFunction(
            @Qualifier("userMcpTransport") WebMvcStatelessServerTransport userTransport,
            @Qualifier("adminMcpTransport") WebMvcStatelessServerTransport adminTransport
    ) {
        return userTransport.getRouterFunction().and(adminTransport.getRouterFunction());
    }

    private static WebMvcStatelessServerTransport createTransport(String endpoint, McpJsonMapper jsonMapper) {
        return WebMvcStatelessServerTransport.builder()
                .jsonMapper(jsonMapper)
                .messageEndpoint(endpoint)
                .contextExtractor(McpTransportConfiguration::extractContext)
                .build();
    }

    private static McpStatelessSyncServer createServer(
            String name,
            String instructions,
            WebMvcStatelessServerTransport transport,
            McpJsonMapper jsonMapper,
            McpProperties properties,
            List<SyncToolSpecification> tools
    ) {
        return McpServer.sync(transport)
                .jsonMapper(jsonMapper)
                .serverInfo(name, properties.version())
                .instructions(instructions)
                .requestTimeout(properties.requestTimeout())
                .capabilities(ServerCapabilities.builder().tools(false).build())
                .tools(tools)
                .build();
    }

    private static McpTransportContext extractContext(ServerRequest request) {
        return request.principal()
                .filter(Authentication.class::isInstance)
                .map(Authentication.class::cast)
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getPrincipal)
                .filter(User.class::isInstance)
                .map(User.class::cast)
                .map(user -> McpTransportContext.create(
                        Map.of(
                                McpTools.USER_ID_CONTEXT_KEY,
                                user.getId(),
                                McpTools.ROLE_CONTEXT_KEY,
                                user.getRole()
                        )
                ))
                .orElse(McpTransportContext.EMPTY);
    }
}
