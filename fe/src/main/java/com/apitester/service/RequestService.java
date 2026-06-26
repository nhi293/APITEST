package com.apitester.service;

import com.apitester.dto.*;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class RequestService {
    private final HttpClientService httpClient;

    public RequestService() {
        this.httpClient = HttpClientService.getInstance();
    }

    // Request execution
    public CompletableFuture<ApiResponse<RequestExecutionResponse>> sendRequest(SendRequestDto request) {
        return httpClient.post("/request/send", request)
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<RequestExecutionResponse>>() {}));
    }

    // History
    public CompletableFuture<ApiResponse<List<HistoryResponse>>> getHistory() {
        return httpClient.get("/history")
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<List<HistoryResponse>>>() {}));
    }

    public CompletableFuture<ApiResponse<Void>> deleteHistory(Long id) {
        return httpClient.delete("/history/" + id)
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<Void>>() {}));
    }

    public CompletableFuture<ApiResponse<Void>> clearHistory() {
        return httpClient.delete("/history/clear")
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<Void>>() {}));
    }

    // Collections
    public CompletableFuture<ApiResponse<List<CollectionResponse>>> getCollections() {
        return httpClient.get("/collections")
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<List<CollectionResponse>>>() {}));
    }

    public CompletableFuture<ApiResponse<CollectionResponse>> createCollection(CreateCollectionRequest request) {
        return httpClient.post("/collections", request)
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<CollectionResponse>>() {}));
    }

    public CompletableFuture<ApiResponse<CollectionResponse>> updateCollection(Long id, CreateCollectionRequest request) {
        return httpClient.put("/collections/" + id, request)
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<CollectionResponse>>() {}));
    }

    public CompletableFuture<ApiResponse<Void>> deleteCollection(Long id) {
        return httpClient.delete("/collections/" + id)
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<Void>>() {}));
    }

    // Saved Requests
    public CompletableFuture<ApiResponse<List<SavedRequestResponse>>> getCollectionRequests(Long collectionId) {
        return httpClient.get("/collections/" + collectionId + "/requests")
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<List<SavedRequestResponse>>>() {}));
    }

    public CompletableFuture<ApiResponse<SavedRequestResponse>> saveRequest(Long collectionId, SaveRequestDto request) {
        return httpClient.post("/collections/" + collectionId + "/requests", request)
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<SavedRequestResponse>>() {}));
    }

    public CompletableFuture<ApiResponse<Void>> deleteRequest(Long collectionId, Long requestId) {
        return httpClient.delete("/collections/" + collectionId + "/requests/" + requestId)
                .thenApply(response -> httpClient.parseResponse(
                        response, new TypeReference<ApiResponse<Void>>() {}));
    }
}
