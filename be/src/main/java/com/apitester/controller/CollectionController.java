package com.apitester.controller;

import com.apitester.dto.request.CreateCollectionRequest;
import com.apitester.dto.request.SaveRequestDto;
import com.apitester.dto.response.ApiResponse;
import com.apitester.dto.response.CollectionResponse;
import com.apitester.dto.response.SavedRequestResponse;
import com.apitester.security.AuthenticatedUserService;
import com.apitester.service.CollectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collections")
@RequiredArgsConstructor
@Slf4j
public class CollectionController {

    private final CollectionService collectionService;
    private final AuthenticatedUserService authenticatedUserService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CollectionResponse>>> getCollections() {
        Long userId = authenticatedUserService.getCurrentUserId();
        log.debug("Fetching collections for authenticated user: {}", userId);
        List<CollectionResponse> collections = collectionService.getCollections(userId);
        return ResponseEntity.ok(ApiResponse.success("Collections retrieved", collections));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CollectionResponse>> createCollection(
            @Valid @RequestBody CreateCollectionRequest request) {
        Long userId = authenticatedUserService.getCurrentUserId();
        log.info("Creating collection '{}' for authenticated user: {}", request.getName(), userId);
        CollectionResponse response = collectionService.createCollection(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Collection created", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CollectionResponse>> updateCollection(
            @PathVariable("id") Long id,
            @Valid @RequestBody CreateCollectionRequest request) {
        log.info("Updating collection: {}", id);
        CollectionResponse response = collectionService.updateCollection(id, request);
        return ResponseEntity.ok(ApiResponse.success("Collection updated", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCollection(@PathVariable("id") Long id) {
        log.info("Deleting collection: {}", id);
        collectionService.deleteCollection(id);
        return ResponseEntity.ok(ApiResponse.success("Collection deleted", null));
    }

    @GetMapping("/{id}/requests")
    public ResponseEntity<ApiResponse<List<SavedRequestResponse>>> getCollectionRequests(@PathVariable("id") Long id) {
        log.debug("Fetching requests for collection: {}", id);
        List<SavedRequestResponse> requests = collectionService.getCollectionRequests(id);
        return ResponseEntity.ok(ApiResponse.success("Requests retrieved", requests));
    }

    @PostMapping("/{id}/requests")
    public ResponseEntity<ApiResponse<SavedRequestResponse>> saveRequest(
            @PathVariable("id") Long id,
            @Valid @RequestBody SaveRequestDto request) {
        log.info("Saving request '{}' to collection: {}", request.getName(), id);
        SavedRequestResponse response = collectionService.saveRequest(id, request);
        return ResponseEntity.ok(ApiResponse.success("Request saved", response));
    }

    @DeleteMapping("/{collectionId}/requests/{requestId}")
    public ResponseEntity<ApiResponse<Void>> deleteRequest(
            @PathVariable("collectionId") Long collectionId,
            @PathVariable("requestId") Long requestId) {
        log.info("Deleting request {} from collection {}", requestId, collectionId);
        collectionService.deleteRequest(collectionId, requestId);
        return ResponseEntity.ok(ApiResponse.success("Request deleted", null));
    }
}
