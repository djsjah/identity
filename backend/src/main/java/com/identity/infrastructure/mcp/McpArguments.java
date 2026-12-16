package com.identity.infrastructure.mcp;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.identity.app.utils.UtcDateTimes;

final class McpArguments {
    private static final int MIN_LIMIT = 1;
    private static final int MIN_STRING_LENGTH = 1;
    private static final int DATE_LENGTH = 10;

    private static final String FROM_ARGUMENT = "from";
    private static final String TO_ARGUMENT = "to";

    private static final String INVALID_ARGUMENT = "Missing or invalid argument: %s";
    private static final String INVALID_ARGUMENTS = "Missing or unexpected tool arguments";
    private static final String INVALID_DATE_RANGE = "Invalid date range";
    private static final String PERIOD_LIMIT_EXCEEDED = "Period must not exceed %d days";

    record DateRange(LocalDate from, LocalDate to) { }

    private McpArguments() { }

    static Map<String, Object> stringProperty(int maxLength, String description) {
        return Map.of(
                "type", "string",
                "description", description,
                "minLength", MIN_STRING_LENGTH,
                "maxLength", maxLength
        );
    }

    static Map<String, Object> limitProperty(int maximum, String description) {
        return Map.of(
                "type", "integer",
                "description", description,
                "minimum", MIN_LIMIT,
                "maximum", maximum
        );
    }

    static Map<String, Object> periodProperties(String fromDescription, String toDescription) {
        return Map.of(
                FROM_ARGUMENT, dateProperty(fromDescription),
                TO_ARGUMENT, dateProperty(toDescription)
        );
    }

    static void validateArguments(McpSchema.CallToolRequest request, Map<String, Object> schemaProperties) {
        Map<String, Object> arguments = request.arguments() == null
                ? Map.of()
                : request.arguments();

        if (!arguments.keySet().equals(schemaProperties.keySet())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_ARGUMENTS);
        }
    }

    static String getRequiredString(int maxLength, String name, McpSchema.CallToolRequest request) {
        if (!(request.arguments().get(name) instanceof String text)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_ARGUMENT.formatted(name));
        }
        if (!StringUtils.hasText(text) || text.length() > maxLength) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_ARGUMENT.formatted(name));
        }

        return text;
    }

    static int getRequiredLimit(int maximum, String name, McpSchema.CallToolRequest request) {
        Object value = request.arguments().get(name);
        if (!(value instanceof Integer) && !(value instanceof Long)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_ARGUMENT.formatted(name));
        }

        long limit = ((Number) value).longValue();
        if (limit < MIN_LIMIT || limit > maximum) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_ARGUMENT.formatted(name));
        }

        return (int) limit;
    }

    static DateRange getDateRange(McpSchema.CallToolRequest request) {
        return new DateRange(
                LocalDate.parse(getRequiredString(DATE_LENGTH, FROM_ARGUMENT, request)),
                LocalDate.parse(getRequiredString(DATE_LENGTH, TO_ARGUMENT, request))
        );
    }

    static void validatePeriod(int maxDays, DateRange period) {
        if (period.from().getYear() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_DATE_RANGE);
        }
        if (period.from().isAfter(period.to())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_DATE_RANGE);
        }
        if (period.to().isAfter(UtcDateTimes.nowMicros().toLocalDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_DATE_RANGE);
        }
        if (ChronoUnit.DAYS.between(period.from(), period.to()) + 1 > maxDays) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, PERIOD_LIMIT_EXCEEDED.formatted(maxDays));
        }
    }

    private static Map<String, Object> dateProperty(String description) {
        return Map.of(
                "type", "string",
                "description", description,
                "format", "date",
                "minLength", DATE_LENGTH,
                "maxLength", DATE_LENGTH
        );
    }
}
