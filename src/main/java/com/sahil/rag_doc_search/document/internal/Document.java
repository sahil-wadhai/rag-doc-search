package com.sahil.rag_doc_search.document.internal;

import com.sahil.rag_doc_search.common.datatype.document.AccessLevel;
import com.sahil.rag_doc_search.common.datatype.document.DocumentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "document")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document{

    @Id
    @Column(name="id", nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private String fileType;

    @Column(nullable = false)
    private String objectKey; // Unique key string pointing to MinIO

    @Column(nullable = false)
    private String bucket;

    @Column(nullable = false)
    private Long size;

    @Column(nullable = false)
    private UUID categoryId;

    @Column(nullable = false)
    private UUID author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccessLevel accessLevel;

    @Column(nullable = false)
    private LocalDateTime uploadTime;
}
