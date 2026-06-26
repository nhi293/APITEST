package com.apitester.service;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.RequestExecutionResponse;
import com.apitester.exception.HttpRequestException;
import com.apitester.service.executor.RequestExecutorService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link RequestExecutorService}.
 *
 * <p>Contains two test suites:</p>
 * <ul>
 *   <li><strong>Unit tests</strong> — mock the {@link HttpClient} to verify
 *       request-building logic without network calls.</li>
 *   <li><strong>Integration tests</strong> — tagged {@code "integration"},
 *       hit real endpoints (httpbin.org) and are excluded from default
 *       {@code mvn test} runs.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RequestExecutorService Tests")
class RequestExecutorServiceTest {

    // ──────────────────────────────────────────────────────────
    // UNIT TESTS (mocked HttpClient)
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Unit Tests — Mocked HttpClient")
    class UnitTests {

        private HttpClient mockHttpClient;
        private RequestExecutorService service;

        @SuppressWarnings("unchecked")
        private HttpResponse<String> createMockResponse(int statusCode, String body, Map<String, java.util.List<String>> headers) {
            HttpResponse<String> mockResponse = mock(HttpResponse.class);
            when(mockResponse.statusCode()).thenReturn(statusCode);
            when(mockResponse.body()).thenReturn(body);

            // Build mock headers
            var mockHeaders = mock(java.net.http.HttpHeaders.class);
            when(mockHeaders.map()).thenReturn(headers != null ? headers : Map.of());
            when(mockResponse.headers()).thenReturn(mockHeaders);

            return mockResponse;
        }

        @BeforeEach
        void setUp() {
            mockHttpClient = mock(HttpClient.class);
            service = new RequestExecutorService(mockHttpClient);
        }

        @Test
        @DisplayName("Should execute GET request and return response with status, body, and duration")
        void testExecuteGetRequest() throws Exception {
            // Arrange
            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("GET");
            dto.setUrl("https://api.example.com/data");
            dto.setHeaders(Map.of("Accept", "application/json"));

            String responseBody = "{\"id\":1,\"name\":\"Test\"}";
            HttpResponse<String> mockResp = createMockResponse(200, responseBody,
                    Map.of("Content-Type", java.util.List.of("application/json")));

            when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenReturn(mockResp);

            // Act
            RequestExecutionResponse result = service.executeRequest(dto);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatusCode()).isEqualTo(200);
            assertThat(result.getResponseBody()).isEqualTo(responseBody);
            assertThat(result.getDurationMs()).isGreaterThanOrEqualTo(0);
            assertThat(result.getResponseHeaders()).containsKey("Content-Type");

            verify(mockHttpClient).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
        }

        @Test
        @DisplayName("Should execute POST request with JSON body")
        void testExecutePostRequest() throws Exception {
            // Arrange
            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("POST");
            dto.setUrl("https://api.example.com/data");
            dto.setBody("{\"test\":\"value\"}");
            dto.setHeaders(Map.of("Content-Type", "application/json"));

            String responseBody = "{\"status\":\"created\"}";
            HttpResponse<String> mockResp = createMockResponse(201, responseBody,
                    Map.of("Content-Type", java.util.List.of("application/json")));

            when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenReturn(mockResp);

            // Act
            RequestExecutionResponse result = service.executeRequest(dto);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatusCode()).isEqualTo(201);
            assertThat(result.getResponseBody()).isEqualTo(responseBody);
            assertThat(result.getDurationMs()).isGreaterThanOrEqualTo(0);

            // Verify the HttpClient was called
            verify(mockHttpClient).send(
                    argThat(request -> {
                        assertThat(request.method()).isEqualTo("POST");
                        assertThat(request.uri().toString()).isEqualTo("https://api.example.com/data");
                        return true;
                    }),
                    any(HttpResponse.BodyHandler.class)
            );
        }

        @Test
        @DisplayName("Should execute PUT request")
        void testExecutePutRequest() throws Exception {
            // Arrange
            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("PUT");
            dto.setUrl("https://api.example.com/data/1");
            dto.setBody("{\"name\":\"Updated\"}");
            dto.setHeaders(Map.of("Content-Type", "application/json"));

            HttpResponse<String> mockResp = createMockResponse(200, "{\"name\":\"Updated\"}",
                    Map.of("Content-Type", java.util.List.of("application/json")));

            when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenReturn(mockResp);

            // Act
            RequestExecutionResponse result = service.executeRequest(dto);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatusCode()).isEqualTo(200);

            verify(mockHttpClient).send(
                    argThat(req -> "PUT".equals(req.method())),
                    any(HttpResponse.BodyHandler.class)
            );
        }

        @Test
        @DisplayName("Should execute DELETE request")
        void testExecuteDeleteRequest() throws Exception {
            // Arrange
            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("DELETE");
            dto.setUrl("https://api.example.com/data/1");
            dto.setHeaders(Map.of());

            HttpResponse<String> mockResp = createMockResponse(204, "",
                    Map.of());

            when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenReturn(mockResp);

            // Act
            RequestExecutionResponse result = service.executeRequest(dto);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatusCode()).isEqualTo(204);

            verify(mockHttpClient).send(
                    argThat(req -> "DELETE".equals(req.method())),
                    any(HttpResponse.BodyHandler.class)
            );
        }

        @Test
        @DisplayName("Should throw HttpRequestException on I/O failure")
        void testExecuteRequest_IOFailure() throws Exception {
            // Arrange
            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("GET");
            dto.setUrl("https://api.example.com/timeout");
            dto.setHeaders(Map.of());

            when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenThrow(new IOException("Connection refused"));

            // Act & Assert
            assertThatThrownBy(() -> service.executeRequest(dto))
                    .isInstanceOf(HttpRequestException.class)
                    .hasMessageContaining("Connection");
        }

        @Test
        @DisplayName("Should throw HttpRequestException on interruption")
        void testExecuteRequest_Interrupted() throws Exception {
            // Arrange
            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("GET");
            dto.setUrl("https://api.example.com/slow");
            dto.setHeaders(Map.of());

            when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenThrow(new InterruptedException("Request interrupted"));

            // Act & Assert
            assertThatThrownBy(() -> service.executeRequest(dto))
                    .isInstanceOf(HttpRequestException.class);
        }

        @Test
        @DisplayName("Should include custom headers in request")
        void testExecuteRequest_WithCustomHeaders() throws Exception {
            // Arrange
            Map<String, String> customHeaders = new HashMap<>();
            customHeaders.put("Authorization", "Bearer test-token");
            customHeaders.put("X-Custom-Header", "custom-value");

            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("GET");
            dto.setUrl("https://api.example.com/secured");
            dto.setHeaders(customHeaders);

            HttpResponse<String> mockResp = createMockResponse(200, "{}",
                    Map.of("Content-Type", java.util.List.of("application/json")));

            when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenReturn(mockResp);

            // Act
            RequestExecutionResponse result = service.executeRequest(dto);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatusCode()).isEqualTo(200);

            verify(mockHttpClient).send(
                    argThat(request -> {
                        // Verify custom headers were set on the request
                        assertThat(request.headers().firstValue("Authorization"))
                                .isPresent()
                                .hasValue("Bearer test-token");
                        assertThat(request.headers().firstValue("X-Custom-Header"))
                                .isPresent()
                                .hasValue("custom-value");
                        return true;
                    }),
                    any(HttpResponse.BodyHandler.class)
            );
        }
    }

    // ──────────────────────────────────────────────────────────
    // INTEGRATION TESTS (real HTTP calls)
    // ──────────────────────────────────────────────────────────

    @Nested
    @Tag("integration")
    @DisplayName("Integration Tests — Real HTTP Calls")
    class IntegrationTests {

        private RequestExecutorService service;

        @BeforeEach
        void setUp() {
            // Uses a real HttpClient for integration testing
            service = new RequestExecutorService();
        }

        @Test
        @DisplayName("Should execute real GET request to httpbin.org")
        void testExecuteGetRequest_Integration() {
            // Arrange
            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("GET");
            dto.setUrl("https://httpbin.org/get");
            dto.setHeaders(Map.of("Accept", "application/json"));

            // Act
            RequestExecutionResponse result = service.executeRequest(dto);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatusCode()).isEqualTo(200);
            assertThat(result.getResponseBody()).isNotEmpty();
            assertThat(result.getResponseBody()).contains("httpbin.org");
            assertThat(result.getDurationMs()).isGreaterThan(0);
        }

        @Test
        @DisplayName("Should execute real POST request to httpbin.org")
        void testExecutePostRequest_Integration() {
            // Arrange
            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("POST");
            dto.setUrl("https://httpbin.org/post");
            dto.setBody("{\"test\":\"value\"}");
            dto.setHeaders(Map.of("Content-Type", "application/json"));

            // Act
            RequestExecutionResponse result = service.executeRequest(dto);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatusCode()).isEqualTo(200);
            assertThat(result.getResponseBody()).contains("\"test\"");
            assertThat(result.getResponseBody()).contains("\"value\"");
            assertThat(result.getDurationMs()).isGreaterThan(0);
        }

        @Test
        @DisplayName("Should handle 404 from httpbin.org")
        void testExecuteRequest_NotFound_Integration() {
            // Arrange
            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("GET");
            dto.setUrl("https://httpbin.org/status/404");
            dto.setHeaders(Map.of());

            // Act
            RequestExecutionResponse result = service.executeRequest(dto);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatusCode()).isEqualTo(404);
        }

        @Test
        @DisplayName("Should handle timeout scenario")
        void testExecuteRequest_Timeout_Integration() {
            // Arrange — httpbin.org/delay/30 waits 30 seconds, our client should time out
            SendRequestDto dto = new SendRequestDto();
            dto.setMethod("GET");
            dto.setUrl("https://httpbin.org/delay/60");
            dto.setHeaders(Map.of());

            // Act & Assert — should throw or return timeout-related error
            assertThatThrownBy(() -> service.executeRequest(dto))
                    .isInstanceOf(HttpRequestException.class);
        }
    }
}
