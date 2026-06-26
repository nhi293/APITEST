package com.apitester.service;

import com.apitester.config.AppConfig;
import com.apitester.session.SessionManager;
import com.apitester.util.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class HttpClientService {
    private static HttpClientService instance;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private HttpClientService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(AppConfig.getInstance().getTimeoutSeconds()))
                .build();
        this.objectMapper = JsonUtils.getMapper();
    }

    public static synchronized HttpClientService getInstance() {
        if (instance == null) {
            instance = new HttpClientService();
        }
        return instance;
    }

    private String getBaseUrl() {
        return AppConfig.getInstance().getBaseUrl();
    }

    public CompletableFuture<HttpResponse<String>> get(String path) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(getBaseUrl() + path))
                .GET()
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(AppConfig.getInstance().getTimeoutSeconds()));

        addAuthHeader(builder);

        return httpClient.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    public CompletableFuture<HttpResponse<String>> post(String path, Object body) {
        return post(path, body, Duration.ofSeconds(AppConfig.getInstance().getTimeoutSeconds()));
    }

    public CompletableFuture<HttpResponse<String>> post(String path, Object body, Duration timeout) {
        try {
            String jsonBody = objectMapper.writeValueAsString(body);

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(getBaseUrl() + path))
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .header("Content-Type", "application/json")
                    .timeout(timeout);

            addAuthHeader(builder);

            return httpClient.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    public CompletableFuture<HttpResponse<String>> put(String path, Object body) {
        try {
            String jsonBody = objectMapper.writeValueAsString(body);

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(getBaseUrl() + path))
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(AppConfig.getInstance().getTimeoutSeconds()));

            addAuthHeader(builder);

            return httpClient.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    public CompletableFuture<HttpResponse<String>> delete(String path) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(getBaseUrl() + path))
                .DELETE()
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(AppConfig.getInstance().getTimeoutSeconds()));

        addAuthHeader(builder);

        return httpClient.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    public <T> T parseResponse(HttpResponse<String> response, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(response.body(), typeReference);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse response: " + e.getMessage(), e);
        }
    }

    private void addAuthHeader(HttpRequest.Builder builder) {
        SessionManager session = SessionManager.getInstance();
        if (session.isLoggedIn()) {
            builder.header("Authorization", "Bearer " + session.getToken());
        }
    }
}
