package com.apitester.repository;

import com.apitester.entity.SavedRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface SavedRequestRepository extends JpaRepository<SavedRequest, Long> {

    List<SavedRequest> findByCollectionId(Long collectionId);

    @Transactional
    void deleteByCollectionId(Long collectionId);
}
