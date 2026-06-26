package com.apitester.service.impl;

import com.apitester.dto.request.CreateCollectionRequest;
import com.apitester.dto.request.SaveRequestDto;
import com.apitester.dto.response.CollectionResponse;
import com.apitester.dto.response.SavedRequestResponse;
import com.apitester.entity.ApiCollection;
import com.apitester.exception.ResourceNotFoundException;
import com.apitester.mapper.CollectionMapper;
import com.apitester.mapper.SavedRequestMapper;
import com.apitester.repository.CollectionRepository;
import com.apitester.repository.SavedRequestRepository;
import com.apitester.repository.UserRepository;
import com.apitester.service.CollectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CollectionServiceImpl implements CollectionService {

    private final CollectionRepository collectionRepository;
    private final SavedRequestRepository savedRequestRepository;
    private final UserRepository userRepository;

    @Override
    public List<CollectionResponse> getCollections(Long userId) {
        log.debug("Fetching collections for user: {}", userId);
        return collectionRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(CollectionMapper::toCollectionResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CollectionResponse createCollection(CreateCollectionRequest request, Long userId) {
        log.info("Creating collection '{}' for user: {}", request.getName(), userId);
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        ApiCollection collection = CollectionMapper.toEntity(request, userId);
        collection = collectionRepository.save(collection);
        return CollectionMapper.toCollectionResponse(collection);
    }

    @Override
    @Transactional
    public CollectionResponse updateCollection(Long id, CreateCollectionRequest request) {
        log.info("Updating collection: {}", id);
        ApiCollection collection = collectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collection", id));
        collection.setName(request.getName());
        collection.setDescription(request.getDescription());
        collection = collectionRepository.save(collection);
        return CollectionMapper.toCollectionResponse(collection);
    }

    @Override
    @Transactional
    public void deleteCollection(Long id) {
        log.info("Deleting collection: {}", id);
        if (!collectionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Collection", id);
        }
        collectionRepository.deleteById(id);
    }

    @Override
    public List<SavedRequestResponse> getCollectionRequests(Long collectionId) {
        log.debug("Fetching requests for collection: {}", collectionId);
        return savedRequestRepository.findByCollectionId(collectionId).stream()
                .map(SavedRequestMapper::toSavedRequestResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SavedRequestResponse saveRequest(Long collectionId, SaveRequestDto request) {
        log.info("Saving request '{}' to collection: {}", request.getName(), collectionId);
        ApiCollection collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Collection", collectionId));
        var savedRequest = SavedRequestMapper.toEntity(request, collectionId);
        savedRequest.setCollection(collection);
        savedRequest = savedRequestRepository.save(savedRequest);
        return SavedRequestMapper.toSavedRequestResponse(savedRequest);
    }

    @Override
    @Transactional
    public void deleteRequest(Long collectionId, Long requestId) {
        log.info("Deleting request {} from collection {}", requestId, collectionId);
        if (!savedRequestRepository.existsById(requestId)) {
            throw new ResourceNotFoundException("SavedRequest", requestId);
        }
        savedRequestRepository.deleteById(requestId);
    }
}
