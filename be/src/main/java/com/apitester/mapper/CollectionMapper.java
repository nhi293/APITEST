package com.apitester.mapper;

import com.apitester.dto.request.CreateCollectionRequest;
import com.apitester.dto.response.CollectionResponse;
import com.apitester.entity.ApiCollection;

public class CollectionMapper {

    private CollectionMapper() {}

    public static CollectionResponse toCollectionResponse(ApiCollection entity) {
        return CollectionResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .requestCount(entity.getSavedRequests() != null ? entity.getSavedRequests().size() : 0)
                .build();
    }

    public static ApiCollection toEntity(CreateCollectionRequest request, Long userId) {
        return ApiCollection.builder()
                .userId(userId)
                .name(request.getName())
                .description(request.getDescription())
                .build();
    }
}
