package com.apitester.service.ai;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.AiAnalysisResponse;
import com.apitester.dto.response.RequestExecutionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Rule-based analysis strategy that analyzes HTTP responses
 * based on status codes, response body patterns, and headers.
 */
@Component
@Order(100)
@Slf4j
public class RuleBasedAnalysisStrategy implements AnalysisStrategy {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean canAnalyze(RequestExecutionResponse response) {
        return true; // Can analyze any response as fallback
    }

    @Override
    public AiAnalysisResponse analyze(RequestExecutionResponse response, SendRequestDto request) {
        log.debug("Analyzing response: status={}, url={}", response.getStatusCode(), response.getUrl());

        int statusCode = response.getStatusCode() != null ? response.getStatusCode() : 0;
        String body = response.getResponseBody() != null ? response.getResponseBody() : "";

        List<String> causes = new ArrayList<>();
        List<String> fixes = new ArrayList<>();
        String severity;
        String summary;
        StringBuilder explanation = new StringBuilder();

        // Status code analysis
        if (statusCode >= 200 && statusCode < 300) {
            summary = "Request Successful";
            severity = "INFO";
            explanation.append("The API returned a successful response (HTTP ").append(statusCode).append("). ");

            // Check for empty body on success
            if (body.isBlank()) {
                causes.add("Empty response body may indicate missing return value on the server");
                fixes.add("Verify the API endpoint returns data for this request");
                fixes.add("Check if the server-side handler has a return statement");
                severity = "WARNING";
                summary = "Successful but Empty Response";
                explanation.append("However, the response body is empty, which may be unexpected.");
            }

            // Check for invalid JSON
            if (!body.isBlank() && !isValidJson(body)) {
                causes.add("Response body is not valid JSON");
                fixes.add("Check the Content-Type header of the response");
                fixes.add("Verify the API is configured to return JSON responses");
                severity = "WARNING";
                summary = "Successful but Non-JSON Response";
                explanation.append("The response body could not be parsed as JSON.");
            }
        } else if (statusCode == 400) {
            summary = "Bad Request";
            severity = "WARNING";
            causes.add("Invalid request parameters or query string");
            causes.add("Missing required fields in the request body");
            causes.add("Malformed JSON in the request body");
            causes.add("Data type mismatch (e.g., string instead of number)");
            fixes.add("Review the request body for correct JSON format");
            fixes.add("Check that all required fields are included");
            fixes.add("Verify parameter types match the API specification");
            fixes.add("Validate the request against the API documentation");
            explanation.append("The server could not process the request due to client-side errors. ");
            explanation.append("This typically means the request syntax or data is incorrect.");
        } else if (statusCode == 401) {
            summary = "Unauthorized";
            severity = "ERROR";
            causes.add("Missing authentication token");
            causes.add("Expired JWT token");
            causes.add("Invalid or malformed token");
            causes.add("Wrong credentials (username/password)");
            fixes.add("Ensure the Authorization header includes a valid Bearer token");
            fixes.add("Re-authenticate to obtain a fresh token");
            fixes.add("Check that the token hasn't expired");
            fixes.add("Verify credentials are correct");
            explanation.append("Authentication is required but was not provided or is invalid. ");
            explanation.append("The client must authenticate before accessing this resource.");
        } else if (statusCode == 403) {
            summary = "Forbidden";
            severity = "ERROR";
            causes.add("Insufficient permissions for this resource");
            causes.add("Role-based access control denied the request");
            causes.add("IP or origin blocked by server policy");
            fixes.add("Verify the authenticated user has the required role/permissions");
            fixes.add("Contact the API administrator for access");
            fixes.add("Check if CORS policies are blocking the request");
            explanation.append("The server understood the request but refuses to authorize it. ");
            explanation.append("Unlike 401, re-authenticating will not help.");
        } else if (statusCode == 404) {
            summary = "Not Found";
            severity = "WARNING";
            causes.add("Incorrect endpoint URL");
            causes.add("Resource does not exist");
            causes.add("URL path contains typos");
            causes.add("API version mismatch");
            fixes.add("Double-check the URL spelling and path");
            fixes.add("Verify the resource ID exists");
            fixes.add("Check the API base URL and version");
            fixes.add("Review API documentation for correct endpoint paths");
            explanation.append("The requested resource could not be found on the server. ");
            explanation.append("This usually indicates an incorrect URL or a non-existent resource.");
        } else if (statusCode == 405) {
            summary = "Method Not Allowed";
            severity = "WARNING";
            causes.add("Wrong HTTP method for this endpoint");
            causes.add("Endpoint exists but doesn't support " + (request != null ? request.getMethod() : "this method"));
            fixes.add("Check the API documentation for supported HTTP methods");
            fixes.add("Try using a different HTTP method (GET, POST, PUT, DELETE)");
            explanation.append("The HTTP method used is not supported for this endpoint.");
        } else if (statusCode == 408) {
            summary = "Request Timeout";
            severity = "WARNING";
            causes.add("Server took too long to respond");
            causes.add("Network connectivity issues");
            causes.add("Server is overloaded");
            fixes.add("Retry the request");
            fixes.add("Increase the request timeout value");
            fixes.add("Check network connectivity");
            explanation.append("The server timed out waiting for the request.");
        } else if (statusCode == 415) {
            summary = "Unsupported Media Type";
            severity = "WARNING";
            causes.add("Missing Content-Type header");
            causes.add("Wrong Content-Type value (expected application/json)");
            fixes.add("Add 'Content-Type: application/json' header");
            fixes.add("Ensure the request body matches the declared Content-Type");
            explanation.append("The server refuses the request because the media type is not supported.");
        } else if (statusCode == 422) {
            summary = "Unprocessable Entity";
            severity = "WARNING";
            causes.add("Validation failed on the server side");
            causes.add("Business rule violation");
            causes.add("Semantic errors in the request data");
            fixes.add("Review validation rules in the API documentation");
            fixes.add("Check that data values meet business constraints");
            explanation.append("The server understood the request but cannot process it due to semantic errors.");
        } else if (statusCode == 429) {
            summary = "Too Many Requests";
            severity = "WARNING";
            causes.add("Rate limiting has been triggered");
            causes.add("Too many requests sent in a short period");
            fixes.add("Wait before sending the next request (check Retry-After header)");
            fixes.add("Implement request throttling or backoff strategy");
            fixes.add("Consider using API key with higher rate limits");
            explanation.append("The client has sent too many requests in a given time window.");
        } else if (statusCode == 500) {
            summary = "Internal Server Error";
            severity = "CRITICAL";
            causes.add("Unhandled exception on the server");
            causes.add("Database connection failure");
            causes.add("Backend bug or null pointer exception");
            causes.add("Configuration error on the server");
            fixes.add("Check server logs for the stack trace");
            fixes.add("Report this error to the API maintainer");
            fixes.add("Verify the request doesn't trigger edge cases");
            explanation.append("The server encountered an unexpected condition that prevented it from fulfilling the request. ");
            explanation.append("This is a server-side issue that needs to be investigated.");
        } else if (statusCode == 502) {
            summary = "Bad Gateway";
            severity = "CRITICAL";
            causes.add("Upstream server is down or unreachable");
            causes.add("Proxy or load balancer misconfiguration");
            causes.add("DNS resolution failure for upstream");
            fixes.add("Check if the upstream service is running");
            fixes.add("Verify proxy/load balancer configuration");
            fixes.add("Retry after a short delay");
            explanation.append("The server acting as a gateway received an invalid response from the upstream server.");
        } else if (statusCode == 503) {
            summary = "Service Unavailable";
            severity = "CRITICAL";
            causes.add("Server is overloaded");
            causes.add("Server is under maintenance");
            causes.add("Temporary service outage");
            fixes.add("Wait and retry later");
            fixes.add("Check the Retry-After header for guidance");
            fixes.add("Monitor service status pages");
            explanation.append("The server is temporarily unable to handle the request. This is usually a temporary condition.");
        } else {
            summary = "HTTP " + statusCode + " Response";
            severity = statusCode >= 500 ? "ERROR" : "WARNING";
            causes.add("Uncommon HTTP status code received");
            fixes.add("Refer to HTTP specification for status code " + statusCode);
            explanation.append("Received HTTP status code ").append(statusCode).append(". ");
            explanation.append("Refer to the HTTP specification for details about this status code.");
        }

        // Additional body analysis for error responses
        if (statusCode >= 400 && !body.isBlank()) {
            String bodyLower = body.toLowerCase();
            if (bodyLower.contains("stacktrace") || bodyLower.contains("stack_trace")) {
                causes.add("Server exposed a stack trace in the response (potential security concern)");
                fixes.add("Report the stack trace exposure to the API maintainer");
            }
            if (bodyLower.contains("exception")) {
                causes.add("Server returned an exception message in the response body");
            }
            if (bodyLower.contains("\"error\"") || bodyLower.contains("\"errors\"")) {
                explanation.append("The response body contains error details that may provide more context.");
            }
        }

        return AiAnalysisResponse.builder()
                .errorSummary(summary)
                .possibleCauses(causes)
                .suggestedFixes(fixes)
                .severity(severity)
                .detailedExplanation(explanation.toString())
                .build();
    }

    private boolean isValidJson(String json) {
        try {
            objectMapper.readTree(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
