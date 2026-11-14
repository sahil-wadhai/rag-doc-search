package com.sahil.rag_doc_search.document.web.dto;

import com.sahil.rag_doc_search.common.datatype.document.AccessLevel;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record DocumentUploadRequest(
        @NotNull(message = "FileName is required")
        String fileName,

        @NotNull(message = "AccessLevel is required")
        AccessLevel accessLevel,// e.g., "PUBLIC", "PRIVATE", "RESTRICTED"

        @NotNull(message = "Description is required")
        String description,

        @NotNull(message = "CategoryName is required")
        String categoryName
){}
