package com.apitester.service.executor;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.RequestExecutionResponse;
import com.apitester.exception.HttpRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RequestExecutorService {

    private final HttpClient httpClient;

    public RequestExecutorService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public RequestExecutorService(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public RequestExecutionResponse executeRequest(SendRequestDto request) {
        log.info("Executing {} request to: {}", request.getMethod(), request.getUrl());
        long startTime = System.currentTimeMillis();

        try {
            URI uri = buildUri(request.getUrl(), request.getParams());
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(30));

            // Add headers
            if (request.getHeaders() != null) {
                request.getHeaders().forEach((key, value) -> {
                    if (key != null && value != null && !key.isBlank()) {
                        requestBuilder.header(key, value);
                    }
                });
            }

            // Set method and body
            switch (request.getMethod().toUpperCase()) {
                case "GET" -> requestBuilder.GET();
                case "DELETE" -> requestBuilder.DELETE();
                case "POST" -> requestBuilder.POST(bodyPublisher(request.getBody()));
                case "PUT" -> requestBuilder.PUT(bodyPublisher(request.getBody()));
                default -> throw new HttpRequestException("Unsupported HTTP method: " + request.getMethod());
            }

            HttpResponse<String> response = httpClient.send(requestBuilder.build(),
                    HttpResponse.BodyHandlers.ofString());

            long durationMs = System.currentTimeMillis() - startTime;

            // Flatten response headers
            Map<String, String> responseHeaders = new LinkedHashMap<>();
            response.headers().map().forEach((key, values) -> {
                if (key != null) {
                    responseHeaders.put(key, String.join(", ", values));
                }
            });

            log.info("Response: {} {} - Status: {} - Duration: {}ms",
                    request.getMethod(), request.getUrl(), response.statusCode(), durationMs);

            return RequestExecutionResponse.builder()
                    .statusCode(response.statusCode())
                    .responseBody(response.body())
                    .responseHeaders(responseHeaders)
                    .durationMs(durationMs)
                    .method(request.getMethod())
                    .url(request.getUrl())
                    .build();

        } catch (HttpRequestException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HttpRequestException("Request interrupted: " + e.getMessage(), e);
        } catch (Exception e) {
            long durationMs = System.currentTimeMillis() - startTime;
            log.error("Request failed after {}ms: {}", durationMs, e.getMessage());
            throw new HttpRequestException("Request failed: " + e.getMessage(), e);
        }
    }

    private URI buildUri(String url, Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return URI.create(url);
        }

        String queryString = params.entrySet().stream()
                .filter(e -> e.getKey() != null && e.getValue() != null)
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)
                        + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));

        String separator = url.contains("?") ? "&" : "?";
        return URI.create(url + separator + queryString);
    }

    private HttpRequest.BodyPublisher bodyPublisher(String body) {
        if (body == null || body.isBlank()) {
            return HttpRequest.BodyPublishers.noBody();
        }
        return HttpRequest.BodyPublishers.ofString(body);
    }
}
