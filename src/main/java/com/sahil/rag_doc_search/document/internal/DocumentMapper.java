package com.sahil.rag_doc_search.document.internal;

import com.sahil.rag_doc_search.document.web.dto.DocumentUploadRequest;
import com.sahil.rag_doc_search.document.web.dto.DocumentUploadResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DocumentMapper{
    DocumentUploadResponse toDto(Document document);
    Document toEntity(DocumentUploadRequest documentRequest);
}
