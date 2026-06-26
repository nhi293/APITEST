package com.apitester.mapper;

import com.apitester.dto.request.SaveRequestDto;
import com.apitester.dto.response.SavedRequestResponse;
import com.apitester.entity.SavedRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public class SavedRequestMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private SavedRequestMapper() {}

    public static SavedRequestResponse toSavedRequestResponse(SavedRequest entity) {
        return SavedRequestResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .method(entity.getMethod())
                .url(entity.getUrl())
                .headers(jsonToMap(entity.getHeaders()))
                .body(entity.getBody())
                .build();
    }

    public static SavedRequest toEntity(SaveRequestDto request, Long collectionId) {
        return SavedRequest.builder()
                .collectionId(collectionId)
                .name(request.getName())
                .method(request.getMethod())
                .url(request.getUrl())
                .headers(mapToJson(request.getHeaders()))
                .body(request.getBody())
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

    private static Map<String, String> jsonToMap(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return Map.of();
        }
    }
}
