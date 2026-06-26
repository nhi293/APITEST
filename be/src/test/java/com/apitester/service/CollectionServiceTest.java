package com.apitester.service;

import com.apitester.dto.request.CreateCollectionRequest;
import com.apitester.dto.request.SaveRequestDto;
import com.apitester.dto.response.CollectionResponse;
import com.apitester.dto.response.SavedRequestResponse;
import com.apitester.entity.ApiCollection;
import com.apitester.entity.SavedRequest;
import com.apitester.exception.ResourceNotFoundException;
import com.apitester.repository.CollectionRepository;
import com.apitester.repository.SavedRequestRepository;
import com.apitester.repository.UserRepository;
import com.apitester.service.impl.CollectionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CollectionServiceImpl}.
 *
 * <p>Covers CRUD operations on collections and saved requests,
 * including not-found edge cases.</p>
 *
 * <p>Note: CollectionMapper and SavedRequestMapper use static methods,
 * so they cannot be mocked. Tests verify repository interactions and
 * validate returned data through the real mapper logic.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CollectionService Tests")
class CollectionServiceTest {

    @Mock
    private CollectionRepository collectionRepository;

    @Mock
    private SavedRequestRepository savedRequestRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CollectionServiceImpl collectionService;

    private ApiCollection testCollection;

    @BeforeEach
    void setUp() {
        testCollection = new ApiCollection();
        testCollection.setId(1L);
        testCollection.setUserId(100L);
        testCollection.setName("My API Collection");
        testCollection.setDescription("Test collection for unit tests");
        testCollection.setCreatedAt(LocalDateTime.now());
        testCollection.setSavedRequests(new ArrayList<>());
    }

    // ──────────────────────────────────────────────────────────
    // GET COLLECTIONS
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Get Collections")
    class GetCollectionsTests {

        @Test
        @DisplayName("Should return mapped collection list for a user")
        void testGetCollections() {
            // Arrange
            ApiCollection second = new ApiCollection();
            second.setId(2L);
            second.setUserId(100L);
            second.setName("Second Collection");
            second.setCreatedAt(LocalDateTime.now());
            second.setSavedRequests(new ArrayList<>());

            List<ApiCollection> collections = List.of(testCollection, second);
            when(collectionRepository.findByUserIdOrderByCreatedAtDesc(100L)).thenReturn(collections);

            // Act
            List<CollectionResponse> result = collectionService.getCollections(100L);

            // Assert
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getName()).isEqualTo("My API Collection");
            assertThat(result.get(1).getName()).isEqualTo("Second Collection");

            verify(collectionRepository).findByUserIdOrderByCreatedAtDesc(100L);
        }

        @Test
        @DisplayName("Should return empty list when user has no collections")
        void testGetCollections_Empty() {
            // Arrange
            when(collectionRepository.findByUserIdOrderByCreatedAtDesc(999L)).thenReturn(List.of());

            // Act
            List<CollectionResponse> result = collectionService.getCollections(999L);

            // Assert
            assertThat(result).isEmpty();
            verify(collectionRepository).findByUserIdOrderByCreatedAtDesc(999L);
        }
    }

    // ──────────────────────────────────────────────────────────
    // CREATE COLLECTION
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Create Collection")
    class CreateCollectionTests {

        @Test
        @DisplayName("Should create collection with correct userId and name")
        void testCreateCollection() {
            // Arrange
            CreateCollectionRequest request = new CreateCollectionRequest();
            request.setName("New Collection");
            request.setDescription("A newly created collection");

            when(userRepository.existsById(100L)).thenReturn(true);
            when(collectionRepository.save(any(ApiCollection.class))).thenAnswer(invocation -> {
                ApiCollection saved = invocation.getArgument(0);
                saved.setId(3L);
                saved.setSavedRequests(new ArrayList<>());
                return saved;
            });

            // Act
            CollectionResponse result = collectionService.createCollection(request, 100L);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(3L);
            assertThat(result.getName()).isEqualTo("New Collection");

            // Verify the entity was created with correct fields
            ArgumentCaptor<ApiCollection> captor = ArgumentCaptor.forClass(ApiCollection.class);
            verify(collectionRepository).save(captor.capture());

            ApiCollection captured = captor.getValue();
            assertThat(captured.getUserId()).isEqualTo(100L);
            assertThat(captured.getName()).isEqualTo("New Collection");
            assertThat(captured.getDescription()).isEqualTo("A newly created collection");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when user does not exist")
        void testCreateCollection_UserNotFound() {
            // Arrange
            CreateCollectionRequest request = new CreateCollectionRequest();
            request.setName("Ghost Collection");

            when(userRepository.existsById(999L)).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> collectionService.createCollection(request, 999L))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(userRepository).existsById(999L);
            verify(collectionRepository, never()).save(any());
        }
    }

    // ──────────────────────────────────────────────────────────
    // UPDATE COLLECTION
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Update Collection")
    class UpdateCollectionTests {

        @Test
        @DisplayName("Should update collection name and description")
        void testUpdateCollection() {
            // Arrange
            when(collectionRepository.findById(1L)).thenReturn(Optional.of(testCollection));

            CreateCollectionRequest updateRequest = new CreateCollectionRequest();
            updateRequest.setName("Updated Name");
            updateRequest.setDescription("Updated description");

            when(collectionRepository.save(any(ApiCollection.class))).thenReturn(testCollection);

            // Act
            CollectionResponse result = collectionService.updateCollection(1L, updateRequest);

            // Assert
            assertThat(result).isNotNull();
            // The entity was mutated in place, so these should reflect the update
            assertThat(testCollection.getName()).isEqualTo("Updated Name");
            assertThat(testCollection.getDescription()).isEqualTo("Updated description");

            verify(collectionRepository).findById(1L);
            verify(collectionRepository).save(testCollection);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when collection not found")
        void testUpdateCollection_NotFound() {
            // Arrange
            when(collectionRepository.findById(999L)).thenReturn(Optional.empty());

            CreateCollectionRequest updateRequest = new CreateCollectionRequest();
            updateRequest.setName("Updated Name");

            // Act & Assert
            assertThatThrownBy(() -> collectionService.updateCollection(999L, updateRequest))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(collectionRepository).findById(999L);
            verify(collectionRepository, never()).save(any());
        }
    }

    // ──────────────────────────────────────────────────────────
    // DELETE COLLECTION
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Delete Collection")
    class DeleteCollectionTests {

        @Test
        @DisplayName("Should delete existing collection")
        void testDeleteCollection() {
            // Arrange
            when(collectionRepository.existsById(1L)).thenReturn(true);
            doNothing().when(collectionRepository).deleteById(1L);

            // Act
            collectionService.deleteCollection(1L);

            // Assert
            verify(collectionRepository).existsById(1L);
            verify(collectionRepository).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when collection not found")
        void testDeleteCollection_NotFound() {
            // Arrange
            when(collectionRepository.existsById(999L)).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> collectionService.deleteCollection(999L))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(collectionRepository).existsById(999L);
            verify(collectionRepository, never()).deleteById(anyLong());
        }
    }

    // ──────────────────────────────────────────────────────────
    // SAVED REQUESTS
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Saved Requests")
    class SavedRequestTests {

        @Test
        @DisplayName("Should save request to the correct collection")
        void testSaveRequest() {
            // Arrange
            SaveRequestDto requestDto = new SaveRequestDto();
            requestDto.setName("Get Users");
            requestDto.setMethod("GET");
            requestDto.setUrl("https://api.example.com/users");

            SavedRequest savedEntity = new SavedRequest();
            savedEntity.setId(10L);
            savedEntity.setCollectionId(1L);
            savedEntity.setName("Get Users");
            savedEntity.setMethod("GET");
            savedEntity.setUrl("https://api.example.com/users");
            savedEntity.setCollection(testCollection);

            when(collectionRepository.findById(1L)).thenReturn(Optional.of(testCollection));
            when(savedRequestRepository.save(any(SavedRequest.class))).thenReturn(savedEntity);

            // Act
            SavedRequestResponse result = collectionService.saveRequest(1L, requestDto);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Get Users");
            assertThat(result.getMethod()).isEqualTo("GET");

            ArgumentCaptor<SavedRequest> captor = ArgumentCaptor.forClass(SavedRequest.class);
            verify(savedRequestRepository).save(captor.capture());

            SavedRequest captured = captor.getValue();
            assertThat(captured.getName()).isEqualTo("Get Users");
            assertThat(captured.getCollection()).isEqualTo(testCollection);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when saving to non-existent collection")
        void testSaveRequest_CollectionNotFound() {
            // Arrange
            SaveRequestDto requestDto = new SaveRequestDto();
            requestDto.setName("Test Request");

            when(collectionRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> collectionService.saveRequest(999L, requestDto))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(savedRequestRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should delete saved request by ID")
        void testDeleteRequest() {
            // Arrange
            when(savedRequestRepository.existsById(10L)).thenReturn(true);
            doNothing().when(savedRequestRepository).deleteById(10L);

            // Act
            collectionService.deleteRequest(1L, 10L);

            // Assert
            verify(savedRequestRepository).deleteById(10L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when deleting non-existent request")
        void testDeleteRequest_NotFound() {
            // Arrange
            when(savedRequestRepository.existsById(999L)).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> collectionService.deleteRequest(1L, 999L))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(savedRequestRepository, never()).deleteById(anyLong());
        }
    }
}
