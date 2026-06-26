package com.apitester.service;

import com.apitester.dto.AiAnalysisResponse;
import com.apitester.dto.AiAnalyzeRequest;
import com.apitester.dto.ApiResponse;
import com.fasterxml.jackson.core.type.TypeReference;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class AiService {
    private final HttpClientService httpClient;

    public AiService() {
        this.httpClient = HttpClientService.getInstance();
    }

    public CompletableFuture<ApiResponse<AiAnalysisResponse>> analyze(AiAnalyzeRequest request) {
        return httpClient.post("/ai/analyze", request, Duration.ofMinutes(3)) // Generous 3-minute timeout for AI analysis
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<AiAnalysisResponse>>() {}));
    }
}
