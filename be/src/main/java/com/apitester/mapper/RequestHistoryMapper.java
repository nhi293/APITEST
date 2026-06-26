package com.apitester.mapper;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.HistoryResponse;
import com.apitester.dto.response.RequestExecutionResponse;
import com.apitester.entity.RequestHistory;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public class RequestHistoryMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private RequestHistoryMapper() {}

    public static HistoryResponse toHistoryResponse(RequestHistory entity) {
        return HistoryResponse.builder()
                .id(entity.getId())
                .method(entity.getMethod())
                .url(entity.getUrl())
                .statusCode(entity.getStatusCode())
                .durationMs(entity.getDurationMs())
                .createdAt(entity.getCreatedAt())
                .requestBody(entity.getRequestBody())
                .responseBody(entity.getResponseBody())
                .headers(entity.getHeaders())
                .responseHeaders(entity.getResponseHeaders())
                .build();
    }

    public static RequestHistory toEntity(SendRequestDto request, RequestExecutionResponse response, Long userId) {
        return RequestHistory.builder()
                .userId(userId)
                .method(request.getMethod())
                .url(request.getUrl())
                .headers(mapToJson(request.getHeaders()))
                .requestBody(request.getBody())
                .responseBody(response.getResponseBody())
                .responseHeaders(mapToJson(response.getResponseHeaders()))
                .statusCode(response.getStatusCode())
                .durationMs(response.getDurationMs())
                .build();
    }

    private static String mapToJson(Map<String, String> map) {
        if (map == null) return null;
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    public static Map<String, String> jsonToMap(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return Map.of();
        }
    }
}
