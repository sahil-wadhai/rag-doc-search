package com.sahil.rag_doc_search.document.web;

import com.sahil.rag_doc_search.common.security.GatewayUserPrincipal;
import com.sahil.rag_doc_search.document.internal.DocumentService;
import com.sahil.rag_doc_search.document.web.dto.DocumentUploadRequest;
import com.sahil.rag_doc_search.document.web.dto.DocumentUploadResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/document")
public class DocumentController{

    private final DocumentService documentService;

    @PostMapping
    public ResponseEntity<DocumentUploadResponse> uploadDocument(
            @RequestPart("file") MultipartFile file,
            @Valid @RequestPart("metadata") DocumentUploadRequest documentMetadata,
            @AuthenticationPrincipal GatewayUserPrincipal user
    ){
        //check entitlement then proceed
        DocumentUploadResponse response =
                documentService.saveDocument(file, documentMetadata, UUID.fromString(user.userId()));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
