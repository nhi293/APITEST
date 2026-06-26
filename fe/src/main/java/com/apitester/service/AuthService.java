package com.apitester.service;

import com.apitester.dto.ApiResponse;
import com.apitester.dto.AuthResponse;
import com.apitester.dto.LoginRequest;
import com.apitester.dto.RegisterRequest;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.concurrent.CompletableFuture;

public class AuthService {
    private final HttpClientService httpClient;

    public AuthService() {
        this.httpClient = HttpClientService.getInstance();
    }

    public CompletableFuture<ApiResponse<AuthResponse>> login(LoginRequest request) {
        return httpClient.post("/auth/login", request)
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<AuthResponse>>() {}));
    }

    public CompletableFuture<ApiResponse<AuthResponse>> register(RegisterRequest request) {
        return httpClient.post("/auth/register", request)
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<AuthResponse>>() {}));
    }
}
