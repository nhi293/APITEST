package com.apitester.service;

import com.apitester.dto.request.CreateCollectionRequest;
import com.apitester.dto.request.SaveRequestDto;
import com.apitester.dto.response.CollectionResponse;
import com.apitester.dto.response.SavedRequestResponse;

import java.util.List;

public interface CollectionService {

    List<CollectionResponse> getCollections(Long userId);

    CollectionResponse createCollection(CreateCollectionRequest request, Long userId);

    CollectionResponse updateCollection(Long id, CreateCollectionRequest request);

    void deleteCollection(Long id);

    List<SavedRequestResponse> getCollectionRequests(Long collectionId);

    SavedRequestResponse saveRequest(Long collectionId, SaveRequestDto request);

    void deleteRequest(Long collectionId, Long requestId);
}
