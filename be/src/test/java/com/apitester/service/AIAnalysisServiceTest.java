package com.apitester.service;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.AiAnalysisResponse;
import com.apitester.dto.response.RequestExecutionResponse;
import com.apitester.service.ai.AIAnalysisService;
import com.apitester.service.ai.AnalysisStrategy;
import com.apitester.service.ai.RuleBasedAnalysisStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for {@link AIAnalysisService}.
 *
 * <p>Uses a real {@link RuleBasedAnalysisStrategy} — no mocking needed since
 * the strategy is pure rule evaluation with no external dependencies.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AIAnalysisService Tests")
class AIAnalysisServiceTest {

    private AIAnalysisService analysisService;

    @BeforeEach
    void setUp() {
        List<AnalysisStrategy> strategies = List.of(new RuleBasedAnalysisStrategy());
        analysisService = new AIAnalysisService(strategies);
    }

    /**
     * Helper to build a minimal {@link RequestExecutionResponse}.
     */
    private RequestExecutionResponse buildResponse(int statusCode, String body) {
        return RequestExecutionResponse.builder()
                .statusCode(statusCode)
                .responseBody(body)
                .durationMs(150L)
                .responseHeaders(Map.of("Content-Type", "application/json"))
                .method("GET")
                .url("http://example.com/api/test")
                .build();
    }

    // ──────────────────────────────────────────────────────────
    // SUCCESS / INFORMATIONAL RESPONSES
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Successful Responses (2xx)")
    class SuccessResponses {

        @Test
        @DisplayName("Should return INFO severity for 200 OK with valid JSON body")
        void testAnalyze_SuccessResponse() {
            // Arrange
            RequestExecutionResponse response = buildResponse(200, "{\"result\":\"ok\"}");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isEqualToIgnoringCase("INFO");
            assertThat(analysis.getErrorSummary()).isNotBlank();
            assertThat(analysis.getSuggestedFixes()).isNotNull();
        }

        @Test
        @DisplayName("Should warn about empty body on 200 OK")
        void testAnalyze_EmptyBody() {
            // Arrange
            RequestExecutionResponse response = buildResponse(200, "");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isIn("INFO", "WARNING");
            // Should flag or mention empty response
            boolean mentionsEmpty = (analysis.getSuggestedFixes() != null &&
                    analysis.getSuggestedFixes().stream()
                            .anyMatch(s -> s.toLowerCase().contains("empty")))
                    || (analysis.getErrorSummary() != null &&
                    analysis.getErrorSummary().toLowerCase().contains("empty"))
                    || (analysis.getPossibleCauses() != null &&
                    analysis.getPossibleCauses().stream()
                            .anyMatch(s -> s.toLowerCase().contains("empty")));
            assertThat(mentionsEmpty).as("Should mention empty response body").isTrue();
        }

        @Test
        @DisplayName("Should warn about non-JSON body on 200 OK")
        void testAnalyze_InvalidJson() {
            // Arrange
            RequestExecutionResponse response = buildResponse(200, "not valid json <html>");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isIn("INFO", "WARNING");
            // Should flag or mention invalid/non-JSON response
            boolean mentionsJson = (analysis.getSuggestedFixes() != null &&
                    analysis.getSuggestedFixes().stream()
                            .anyMatch(s -> s.toLowerCase().contains("json")))
                    || (analysis.getErrorSummary() != null &&
                    analysis.getErrorSummary().toLowerCase().contains("json"))
                    || (analysis.getPossibleCauses() != null &&
                    analysis.getPossibleCauses().stream()
                            .anyMatch(s -> s.toLowerCase().contains("json")));
            assertThat(mentionsJson).as("Should mention invalid JSON in response").isTrue();
        }
    }

    // ──────────────────────────────────────────────────────────
    // CLIENT ERROR RESPONSES (4xx)
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Client Error Responses (4xx)")
    class ClientErrorResponses {

        @Test
        @DisplayName("Should identify 400 Bad Request causes")
        void testAnalyze_BadRequest() {
            // Arrange
            RequestExecutionResponse response = buildResponse(400,
                    "{\"error\":\"Invalid request parameters\"}");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isIn("WARNING", "ERROR");
            assertThat(analysis.getErrorSummary()).isNotBlank();
            assertThat(analysis.getErrorSummary().toLowerCase()).contains("bad request");
            assertThat(analysis.getPossibleCauses()).isNotEmpty();
            assertThat(analysis.getPossibleCauses().stream()
                    .anyMatch(c -> c.toLowerCase().contains("parameter")
                            || c.toLowerCase().contains("invalid")
                            || c.toLowerCase().contains("request body")
                            || c.toLowerCase().contains("json")))
                    .as("Should suggest invalid parameters as a possible cause")
                    .isTrue();
        }

        @Test
        @DisplayName("Should identify 401 Unauthorized causes about credentials/token")
        void testAnalyze_Unauthorized() {
            // Arrange
            RequestExecutionResponse response = buildResponse(401,
                    "{\"error\":\"Unauthorized\"}");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isIn("WARNING", "ERROR");
            assertThat(analysis.getErrorSummary()).isNotBlank();
            assertThat(analysis.getPossibleCauses()).isNotEmpty();
            assertThat(analysis.getPossibleCauses().stream()
                    .anyMatch(c -> c.toLowerCase().contains("token")
                            || c.toLowerCase().contains("credential")
                            || c.toLowerCase().contains("auth")
                            || c.toLowerCase().contains("expired")))
                    .as("Should suggest token/credential issues as a cause")
                    .isTrue();
        }

        @Test
        @DisplayName("Should identify 403 Forbidden causes about permissions")
        void testAnalyze_Forbidden() {
            // Arrange
            RequestExecutionResponse response = buildResponse(403,
                    "{\"error\":\"Forbidden\"}");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isIn("WARNING", "ERROR");
            assertThat(analysis.getErrorSummary()).isNotBlank();
            assertThat(analysis.getPossibleCauses()).isNotEmpty();
            assertThat(analysis.getPossibleCauses().stream()
                    .anyMatch(c -> c.toLowerCase().contains("permission")
                            || c.toLowerCase().contains("access")
                            || c.toLowerCase().contains("role")))
                    .as("Should suggest permission issues as a cause")
                    .isTrue();
        }

        @Test
        @DisplayName("Should identify 404 Not Found causes about incorrect URL")
        void testAnalyze_NotFound() {
            // Arrange
            RequestExecutionResponse response = buildResponse(404,
                    "{\"error\":\"Resource not found\"}");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isIn("WARNING", "ERROR");
            assertThat(analysis.getErrorSummary()).isNotBlank();
            assertThat(analysis.getErrorSummary().toLowerCase()).contains("not found");
            assertThat(analysis.getPossibleCauses()).isNotEmpty();
            assertThat(analysis.getPossibleCauses().stream()
                    .anyMatch(c -> c.toLowerCase().contains("url")
                            || c.toLowerCase().contains("endpoint")
                            || c.toLowerCase().contains("path")
                            || c.toLowerCase().contains("resource")))
                    .as("Should suggest incorrect URL/endpoint as a cause")
                    .isTrue();
        }

        @Test
        @DisplayName("Should identify 429 Too Many Requests causes about rate limiting")
        void testAnalyze_TooManyRequests() {
            // Arrange
            RequestExecutionResponse response = buildResponse(429,
                    "{\"error\":\"Rate limit exceeded\"}");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isIn("WARNING", "ERROR");
            assertThat(analysis.getErrorSummary()).isNotBlank();
            assertThat(analysis.getPossibleCauses()).isNotEmpty();
            assertThat(analysis.getPossibleCauses().stream()
                    .anyMatch(c -> c.toLowerCase().contains("rate")
                            || c.toLowerCase().contains("limit")
                            || c.toLowerCase().contains("throttl")))
                    .as("Should suggest rate limiting as a cause")
                    .isTrue();
        }
    }

    // ──────────────────────────────────────────────────────────
    // SERVER ERROR RESPONSES (5xx)
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Server Error Responses (5xx)")
    class ServerErrorResponses {

        @Test
        @DisplayName("Should classify 500 as ERROR or CRITICAL severity")
        void testAnalyze_ServerError() {
            // Arrange
            RequestExecutionResponse response = buildResponse(500,
                    "{\"error\":\"Internal Server Error\"}");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isIn("ERROR", "CRITICAL");
            assertThat(analysis.getErrorSummary()).isNotBlank();
            assertThat(analysis.getErrorSummary().toLowerCase()).containsAnyOf(
                    "server error", "internal", "500");
            assertThat(analysis.getPossibleCauses()).isNotEmpty();
            assertThat(analysis.getSuggestedFixes()).isNotEmpty();
        }

        @Test
        @DisplayName("Should classify 502 Bad Gateway correctly")
        void testAnalyze_BadGateway() {
            // Arrange
            RequestExecutionResponse response = buildResponse(502,
                    "{\"error\":\"Bad Gateway\"}");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isIn("ERROR", "CRITICAL");
            assertThat(analysis.getErrorSummary()).isNotBlank();
            assertThat(analysis.getPossibleCauses()).isNotEmpty();
        }

        @Test
        @DisplayName("Should classify 503 Service Unavailable correctly")
        void testAnalyze_ServiceUnavailable() {
            // Arrange
            RequestExecutionResponse response = buildResponse(503,
                    "{\"error\":\"Service Unavailable\"}");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isIn("ERROR", "CRITICAL");
            assertThat(analysis.getErrorSummary()).isNotBlank();
            assertThat(analysis.getPossibleCauses()).isNotEmpty();
            assertThat(analysis.getSuggestedFixes()).isNotEmpty();
        }
    }

    // ──────────────────────────────────────────────────────────
    // EDGE CASES
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle null body gracefully")
        void testAnalyze_NullBody() {
            // Arrange
            RequestExecutionResponse response = buildResponse(200, null);

            // Act — should not throw
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
        }

        @Test
        @DisplayName("Should handle very large response body")
        void testAnalyze_LargeBody() {
            // Arrange
            String largeBody = "{\"data\":\"" + "x".repeat(10_000) + "\"}";
            RequestExecutionResponse response = buildResponse(200, largeBody);

            // Act — should not throw or hang
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isEqualToIgnoringCase("INFO");
        }

        @Test
        @DisplayName("Should handle uncommon status codes")
        void testAnalyze_UncommonStatusCode() {
            // Arrange — 418 I'm a teapot
            RequestExecutionResponse response = buildResponse(418, "{\"message\":\"I'm a teapot\"}");

            // Act
            AiAnalysisResponse analysis = analysisService.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getSeverity()).isNotBlank();
        }
    }

    @Nested
    @DisplayName("Strategy Fallback Tests")
    class StrategyFallbackTests {

        @Test
        @DisplayName("Should fall back to next strategy when the first one throws an exception")
        void testAnalyze_FallbackOnException() {
            // Arrange
            AnalysisStrategy failingStrategy = new AnalysisStrategy() {
                @Override
                public boolean canAnalyze(RequestExecutionResponse response) {
                    return true;
                }

                @Override
                public AiAnalysisResponse analyze(RequestExecutionResponse response, SendRequestDto request) {
                    throw new RuntimeException("Ollama local service is offline!");
                }
            };

            AnalysisStrategy workingStrategy = new RuleBasedAnalysisStrategy();
            AIAnalysisService service = new AIAnalysisService(List.of(failingStrategy, workingStrategy));

            RequestExecutionResponse response = buildResponse(404, "Not Found");

            // Act
            AiAnalysisResponse analysis = service.analyzeResponse(response, null);

            // Assert
            assertThat(analysis).isNotNull();
            assertThat(analysis.getErrorSummary()).isEqualToIgnoringCase("Not Found");
        }
    }
}
