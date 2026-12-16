package com.identity.infrastructure.mcp;

import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.common.McpTransportContext;
import io.modelcontextprotocol.server.McpStatelessServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.JsonSchema;
import io.modelcontextprotocol.spec.McpSchema.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.identity.app.ErrorMessages;

@Slf4j
@Component
@RequiredArgsConstructor
class McpToolFactory {
    private static final String INVALID_DATE = "Invalid date. Expected YYYY-MM-DD";

    private static final McpSchema.ToolAnnotations READ_ONLY_ANNOTATIONS = new McpSchema.ToolAnnotations(
            null,
            true,
            false,
            true,
            false,
            null
    );

    private final ObjectMapper objectMapper;

    SyncToolSpecification create(
            String name,
            String description,
            BiFunction<McpTransportContext, McpSchema.CallToolRequest, Object> handler,
            Map<String, Object> schemaProperties
    ) {
        Tool definition = Tool.builder()
                .name(name)
                .description(description)
                .inputSchema(new JsonSchema(
                        "object",
                        schemaProperties,
                        List.copyOf(schemaProperties.keySet()),
                        false,
                        null,
                        null
                ))
                .annotations(READ_ONLY_ANNOTATIONS)
                .build();

        return new SyncToolSpecification(
                definition,
                (context, request) -> execute(
                        context,
                        request,
                        handler,
                        schemaProperties
                )
        );
    }

    private CallToolResult execute(
            McpTransportContext context,
            CallToolRequest request,
            BiFunction<McpTransportContext, CallToolRequest, Object> handler,
            Map<String, Object> schemaProperties
    ) {
        try {
            McpArguments.validateArguments(request, schemaProperties);
            return success(handler.apply(context, request));
        }
        catch (DateTimeParseException ex) {
            return error(INVALID_DATE);
        }
        catch (ResponseStatusException ex) {
            if (ex.getStatusCode().is4xxClientError()) {
                return error(
                        ex.getReason() == null
                                ? ErrorMessages.INVALID_REQUEST
                                : ex.getReason()
                );
            }

            log.error("MCP tool execution failed", ex);
            return error(ErrorMessages.INTERNAL_SERVER_ERROR);
        }
        catch (RuntimeException ex) {
            log.error("Unexpected MCP tool execution failure", ex);
            return error(ErrorMessages.INTERNAL_SERVER_ERROR);
        }
    }

    private CallToolResult success(Object result) {
        JsonNode jsonResult = objectMapper.valueToTree(result);
        return CallToolResult.builder()
                .addTextContent(jsonResult.toString())
                .structuredContent(jsonResult)
                .isError(false)
                .build();
    }

    private static CallToolResult error(String message) {
        return CallToolResult.builder()
                .addTextContent(message)
                .isError(true)
                .build();
    }
}
