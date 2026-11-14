package com.sahil.rag_doc_search.document.internal;

import com.sahil.rag_doc_search.common.datatype.document.EventStatus;
import com.sahil.rag_doc_search.contracts.document.DocumentCreated;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class DocumentPersistenceService{

    private final DocumentRepository documentRepository;
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public Document saveDocumentWithOutbox(Document doc){
        Document saved = documentRepository.save(doc);
        DocumentCreated proto = DocumentCreated.newBuilder()
                .setDocumentId(saved.getId().toString())
                .setUserId(saved.getAuthor().toString())
                .setFileName(saved.getFilename())
                .setStorageBucket(saved.getBucket())
                .setStorageObjectKey(saved.getObjectKey())
                .build();

        OutboxEvent event = OutboxEvent.builder()
                .id(UUID.randomUUID())
                .aggregateId(saved.getId())
                .type("DOCUMENT_CREATED")
                .payload(proto.toByteArray())
                .status(EventStatus.PENDING)
                .build();
        outboxEventRepository.save(event);
        return saved;
    }
}
