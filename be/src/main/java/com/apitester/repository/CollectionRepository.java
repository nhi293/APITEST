package com.apitester.repository;

import com.apitester.entity.ApiCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollectionRepository extends JpaRepository<ApiCollection, Long> {

    List<ApiCollection> findByUserIdOrderByCreatedAtDesc(Long userId);
}
