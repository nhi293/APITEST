package com.apitester.service.ai;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.AiAnalysisResponse;
import com.apitester.dto.response.RequestExecutionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Analysis strategy that leverages a local Ollama instance running the Qwen3:8b model.
 * Connects to the /api/generate endpoint with stream: false and JSON format enforced.
 */
@Component
@Order(10) // Prioritize Ollama over RuleBasedAnalysisStrategy (100)
@Slf4j
public class OllamaAnalysisStrategy implements AnalysisStrategy {

    @Value("${app.ai.ollama.enabled:false}")
    private boolean enabled;

    @Value("${app.ai.ollama.base-url:http://localhost:11434}")
    private String baseUrl;

    @Value("${app.ai.ollama.model:qwen3:8b}")
    private String modelName;

    @Value("${app.ai.ollama.timeout-seconds:60}")
    private int timeoutSeconds;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean canAnalyze(RequestExecutionResponse response) {
        if (!enabled) {
            return false;
        }
        return isOllamaOnline();
    }

    private boolean isOllamaOnline() {
        try {
            HttpClient quickClient = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofMillis(1500))
                    .build();

            HttpRequest quickRequest = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl.trim() + "/"))
                    .timeout(Duration.ofMillis(1500))
                    .GET()
                    .build();

            HttpResponse<String> quickResponse = quickClient.send(quickRequest, HttpResponse.BodyHandlers.ofString());
            return quickResponse.statusCode() == 200;
        } catch (Exception e) {
            log.warn("Ollama local service is offline or unreachable: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public AiAnalysisResponse analyze(RequestExecutionResponse response, SendRequestDto request) {
        log.info("Starting local LLM analysis using Ollama - Model: {}, Endpoint: /api/generate", modelName);

        try {
            // 1. Prepare safe context variables (handling null values safely)
            String requestMethod = request.getMethod() != null ? request.getMethod() : "UNKNOWN";
            String requestUrl = request.getUrl() != null ? request.getUrl() : "UNKNOWN";
            String requestHeaders = request.getHeaders() != null ? request.getHeaders().toString() : "{}";
            String requestBody = request.getBody() != null ? request.getBody() : "";
            int responseStatus = response.getStatusCode() != null ? response.getStatusCode() : 0;
            String responseHeaders = response.getResponseHeaders() != null ? response.getResponseHeaders().toString() : "{}";
            String responseBody = response.getResponseBody() != null ? response.getResponseBody() : "";

            // 2. Define standard System instructions
            String systemInstruction = "You are an elite backend engineer and API debugger. " +
                    "Analyze the HTTP Request and HTTP Response. Diagnose any issues, identify possible causes, " +
                    "suggest actionable fixes, evaluate the severity (CRITICAL, ERROR, WARNING, or INFO), " +
                    "and provide a detailed explanation. " +
                    "You MUST reply ONLY with a valid JSON matching this schema: " +
                    "{\n" +
                    "  \"errorSummary\": \"string (short description of the issue)\",\n" +
                    "  \"possibleCauses\": [\"string (array of possible causes)\"],\n" +
                    "  \"suggestedFixes\": [\"string (actionable steps to fix it)\"],\n" +
                    "  \"severity\": \"string (either CRITICAL, ERROR, WARNING, or INFO)\",\n" +
                    "  \"detailedExplanation\": \"string (markdown-formatted detailed explanation)\"\n" +
                    "}";

            // 3. Define User prompt containing request/response context
            String userPrompt = String.format(
                    "--- HTTP REQUEST ---\n" +
                    "Method: %s\n" +
                    "URL: %s\n" +
                    "Headers: %s\n" +
                    "Body: %s\n\n" +
                    "--- HTTP RESPONSE ---\n" +
                    "Status Code: %d\n" +
                    "Headers: %s\n" +
                    "Body: %s",
                    requestMethod, requestUrl, requestHeaders, requestBody,
                    responseStatus, responseHeaders, responseBody
            );

            // 4. Create the JSON payload for Ollama's /api/generate endpoint
            Map<String, Object> payloadMap = Map.of(
                    "model", modelName,
                    "system", systemInstruction,
                    "prompt", userPrompt,
                    "stream", false,
                    "format", "json"
            );
            String payloadJson = objectMapper.writeValueAsString(payloadMap);

            // 5. Build and send HTTP Request using Java 17 HttpClient
            String endpointUrl = baseUrl.trim() + "/api/generate";
            log.debug("Sending POST request to: {}", endpointUrl);

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(endpointUrl))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(timeoutSeconds)) // Configurable timeout for local generation
                    .POST(HttpRequest.BodyPublishers.ofString(payloadJson))
                    .build();

            HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() != 200) {
                log.error("Ollama returned non-200 status code: {}", httpResponse.statusCode());
                throw new RuntimeException("Ollama API returned HTTP status code " + httpResponse.statusCode() + ": " + httpResponse.body());
            }

            // 6. Parse response from Ollama generate API
            var responseNode = objectMapper.readTree(httpResponse.body());
            String textResponse = responseNode.path("response").asText();

            if (textResponse == null || textResponse.isBlank()) {
                throw new RuntimeException("Empty 'response' field returned from local Ollama model");
            }

            log.debug("Raw JSON response from local model: {}", textResponse);

            // 7. Deserialize structural response to DTO
            return objectMapper.readValue(textResponse, AiAnalysisResponse.class);

        } catch (Exception e) {
            log.error("Error occurred while analyzing API response with Ollama strategy: {}", e.getMessage(), e);
            throw new RuntimeException("Ollama analysis failed", e);
        }
    }
}
