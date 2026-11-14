package com.sahil.rag_doc_search.document.internal;

import com.github.f4b6a3.uuid.UuidCreator;
import com.sahil.rag_doc_search.common.datatype.document.DocumentStatus;
import com.sahil.rag_doc_search.contracts.category.grpc.CategoryExistsByNameRequest;
import com.sahil.rag_doc_search.contracts.category.grpc.CategoryExistsByNameResponse;
import com.sahil.rag_doc_search.contracts.category.grpc.CategoryServiceGrpc;
import com.sahil.rag_doc_search.document.web.dto.DocumentUploadRequest;
import com.sahil.rag_doc_search.document.web.dto.DocumentUploadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class DocumentService{

    private static final long MAX_SIZE = 100L * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES = Set.of("pdf", "docx", "txt", "md");

    private final StorageService storageService;
    private final DocumentPersistenceService documentPersistenceService;
    private final DocumentMapper documentMapper;
    private final CategoryServiceGrpc.CategoryServiceBlockingStub categoryStub;

    public DocumentUploadResponse saveDocument(MultipartFile file, DocumentUploadRequest documentUploadRequest, UUID authorId){

        validate(file, documentUploadRequest);

        CategoryExistsByNameResponse category = categoryStub
                .withDeadlineAfter(500, TimeUnit.MILLISECONDS)
                .checkCategoryExistsByName(
                CategoryExistsByNameRequest.newBuilder().setName(documentUploadRequest.categoryName()
                ).build()
        );
        if(!category.getExists()) {
            throw new RuntimeException("Invalid Category Provided: "+documentUploadRequest.categoryName()+" does not exist");
        }

        final String bucket;
        try{
            bucket = storageService.resolveBucket("default");
        }catch (IllegalArgumentException e){
            throw new RuntimeException(e.getMessage());
        }

        UUID documentId = UuidCreator.getTimeOrderedEpoch();
        String safeName = documentUploadRequest.fileName().replaceAll("[^a-zA-Z0-9._-]","_");
        String safeCategory = documentUploadRequest.categoryName().replaceAll("[^a-zA-Z0-9._-]","_");
        String objectKey = safeCategory + "/" + documentId + "/" + safeName;

        try{
            storageService.upload(bucket, objectKey, file.getInputStream(), file.getSize(), file.getContentType());
        }catch(Exception e){
            if(isTimeOut(e)) throw new RuntimeException("Storage Service timeout");
            throw new RuntimeException("File upload to storage failed");
        }

        DocumentUploadResponse response;
        try{
            Document doc = Document.builder()
                    .id(documentId)
                    .author(authorId)
                    .bucket(bucket)
                    .objectKey(objectKey)
                    .filename(safeName)
                    .size(file.getSize())
                    .categoryId(UUID.fromString(category.getCategoryId()))
                    .fileType(file.getContentType())
                    .accessLevel(documentUploadRequest.accessLevel())
                    .status(DocumentStatus.UPLOADED)
                    .build();
            Document saved = documentPersistenceService.saveDocumentWithOutbox(doc);
            response = documentMapper.toDto(saved);
        }catch(Exception e){
            storageService.deleteQuietly(bucket, objectKey);
            throw new RuntimeException("Document Upload failed");
        }
        return response;
    }

    private boolean isTimeOut(Throwable t){
        while(t!=null){
            if(t instanceof InterruptedException) return true;
            t = t.getCause();
        }
        return false;
    }

    private void validate(MultipartFile file, DocumentUploadRequest documentUploadRequest){
        return;
    }
}