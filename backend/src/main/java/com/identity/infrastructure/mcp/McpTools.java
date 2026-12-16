package com.identity.infrastructure.mcp;

import java.util.List;
import java.util.Map;

import io.modelcontextprotocol.common.McpTransportContext;
import io.modelcontextprotocol.server.McpStatelessServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.identity.app.ErrorMessages;
import com.identity.core.admin.report.verification.VerificationHistoryReportService;
import com.identity.core.image.task.ImageVerificationTaskService;
import com.identity.core.image.task.ImageVerificationTaskSummaryService;
import com.identity.core.knowledge.KnowledgeBaseService;
import com.identity.infrastructure.mcp.config.McpInstructionsProperties;
import com.identity.infrastructure.mcp.config.McpProperties;
import com.identity.persistence.user.Role;

@Component
@RequiredArgsConstructor
public class McpTools {
    public static final String USER_ID_CONTEXT_KEY = "userId";
    public static final String ROLE_CONTEXT_KEY = "role";

    private static final int MAX_IMAGE_ID_LENGTH = 255;

    private static final String SEARCH_KNOWLEDGE_BASE = "search_knowledge_base";
    private static final String GET_SYSTEM_CAPABILITIES = "get_system_capabilities";
    private static final String GET_MY_RECENT_VERIFICATIONS = "get_my_recent_verifications";
    private static final String GET_VERIFICATION_CONTEXT = "get_verification_context";
    private static final String GET_MY_VERIFICATION_SUMMARY = "get_my_verification_summary";
    private static final String GET_VERIFICATION_REPORT_DATA = "get_verification_report_data";

    private static final String QUERY_ARGUMENT = "query";
    private static final String LIMIT_ARGUMENT = "limit";
    private static final String IMAGE_ID_ARGUMENT = "imageId";

    private static final String ARTICLES_FIELD = "articles";
    private static final String VERIFICATIONS_FIELD = "verifications";

    private final KnowledgeBaseService knowledgeBaseService;
    private final ImageVerificationTaskSummaryService taskSummaryService;
    private final ImageVerificationTaskService taskService;
    private final VerificationHistoryReportService reportService;
    private final McpToolFactory toolFactory;
    private final McpProperties properties;
    private final McpInstructionsProperties instructions;

    public List<SyncToolSpecification> getUserTools() {
        return List.of(
                toolFactory.create(
                        SEARCH_KNOWLEDGE_BASE,
                        instructions.tools().searchKnowledgeBase(),
                        this::searchKnowledgeBase,
                        Map.of(
                                QUERY_ARGUMENT,
                                McpArguments.stringProperty(
                                        properties.maxQueryLength(),
                                        instructions.arguments().query()
                                )
                        )
                ),
                toolFactory.create(
                        GET_SYSTEM_CAPABILITIES,
                        instructions.tools().getSystemCapabilities(),
                        this::getSystemCapabilities,
                        Map.of()
                ),
                toolFactory.create(
                        GET_MY_RECENT_VERIFICATIONS,
                        instructions.tools().getMyRecentVerifications(),
                        this::getMyRecentVerifications,
                        Map.of(
                                LIMIT_ARGUMENT,
                                McpArguments.limitProperty(
                                        properties.maxRecentVerifications(),
                                        instructions.arguments().limit()
                                )
                        )
                ),
                toolFactory.create(
                        GET_VERIFICATION_CONTEXT,
                        instructions.tools().getVerificationContext(),
                        this::getVerificationContext,
                        Map.of(
                                IMAGE_ID_ARGUMENT,
                                McpArguments.stringProperty(MAX_IMAGE_ID_LENGTH, instructions.arguments().imageId())
                        )
                ),
                toolFactory.create(
                        GET_MY_VERIFICATION_SUMMARY,
                        instructions.tools().getMyVerificationSummary(),
                        this::getMyVerificationSummary,
                        McpArguments.periodProperties(instructions.arguments().from(), instructions.arguments().to())
                )
        );
    }

    public List<SyncToolSpecification> getAdminTools() {
        return List.of(
                toolFactory.create(
                        GET_VERIFICATION_REPORT_DATA,
                        instructions.tools().getVerificationReportData(),
                        this::getVerificationReportData,
                        McpArguments.periodProperties(instructions.arguments().from(), instructions.arguments().to())
                )
        );
    }

    private Object searchKnowledgeBase(McpTransportContext context, CallToolRequest request) {
        requirePublicAccess(context);
        return Map.of(
                ARTICLES_FIELD,
                knowledgeBaseService.search(
                        properties.maxKnowledgeResults(),
                        McpArguments.getRequiredString(properties.maxQueryLength(), QUERY_ARGUMENT, request)
                )
        );
    }

    private Object getSystemCapabilities(McpTransportContext context, CallToolRequest request) {
        requirePublicAccess(context);
        return knowledgeBaseService.getCapabilities();
    }

    private Object getMyRecentVerifications(McpTransportContext context, CallToolRequest request) {
        return Map.of(
                VERIFICATIONS_FIELD,
                taskSummaryService.getRecent(
                        getUserId(context),
                        McpArguments.getRequiredLimit(properties.maxRecentVerifications(), LIMIT_ARGUMENT, request)
                )
        );
    }

    private Object getVerificationContext(McpTransportContext context, CallToolRequest request) {
        return taskService.getStatus(
                getUserId(context),
                McpArguments.getRequiredString(MAX_IMAGE_ID_LENGTH, IMAGE_ID_ARGUMENT, request)
        );
    }

    private Object getMyVerificationSummary(McpTransportContext context, CallToolRequest request) {
        McpArguments.DateRange period = McpArguments.getDateRange(request);
        McpArguments.validatePeriod(properties.maxSummaryPeriodDays(), period);
        return taskSummaryService.getSummary(getUserId(context), period.from(), period.to());
    }

    private Object getVerificationReportData(McpTransportContext context, CallToolRequest request) {
        requireRole(Role.ADMIN, context);
        McpArguments.DateRange period = McpArguments.getDateRange(request);
        return reportService.getSummary(period.from(), period.to());
    }

    private static long getUserId(McpTransportContext context) {
        requireRole(Role.USER, context);

        if (!(context.get(USER_ID_CONTEXT_KEY) instanceof Long userId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, ErrorMessages.AUTHENTICATION_REQUIRED);
        }
        if (userId <= 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, ErrorMessages.AUTHENTICATION_REQUIRED);
        }

        return userId;
    }

    private static void requirePublicAccess(McpTransportContext context) {
        if (getRole(context) != null && getRole(context) != Role.USER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, ErrorMessages.ACCESS_DENIED);
        }
    }

    private static void requireRole(Role expectedRole, McpTransportContext context) {
        if (getRole(context) == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, ErrorMessages.AUTHENTICATION_REQUIRED);
        }
        if (getRole(context) != expectedRole) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, ErrorMessages.ACCESS_DENIED);
        }
    }

    private static Role getRole(McpTransportContext context) {
        if (context == null) return null;
        return context.get(ROLE_CONTEXT_KEY) instanceof Role role
                ? role
                : null;
    }
}
