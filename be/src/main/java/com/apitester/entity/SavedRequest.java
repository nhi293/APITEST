package com.apitester.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "saved_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "collection_id", insertable = false, updatable = false)
    private Long collectionId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String method;

    @Column(nullable = false)
    private String url;

    @Column(columnDefinition = "TEXT")
    private String headers;

    @Column(columnDefinition = "TEXT")
    private String body;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collection_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ApiCollection collection;
}
