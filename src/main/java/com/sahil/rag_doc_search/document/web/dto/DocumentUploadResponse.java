package com.sahil.rag_doc_search.document.web.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record DocumentUploadResponse(
    String filename,
    String objectKey,
    String contentType,
    Long size,
    String categoryName,
    String accessLevel,
    LocalDateTime uploadTime
){}
