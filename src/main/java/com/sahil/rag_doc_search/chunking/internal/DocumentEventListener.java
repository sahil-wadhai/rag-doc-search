package com.sahil.rag_doc_search.chunking.internal;

import com.google.protobuf.InvalidProtocolBufferException;
import com.sahil.rag_doc_search.contracts.document.DocumentCreated;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class DocumentEventListener {

    private final DocumentIngestionService documentIngestionService;

    @KafkaListener(
            topics = "${kafka.topics.document-created}",
            groupId = "document-created-consumer-group"
    )
    public void handleDocumentCreatedEvent(
            @Payload byte [] payload,
            @Header(KafkaHeaders.RECEIVED_KEY) String aggregateId,
            @Header(name = "eventId", required = false) byte[] eventIdBytes,
            @Header(name = "eventType", required = false) byte[] eventTypeBytes
    ){

        String eventId = eventIdBytes != null ? new String(eventIdBytes, StandardCharsets.UTF_8) : "unknown";
        try {
            DocumentCreated event = DocumentCreated.parseFrom(payload);
            documentIngestionService.ingestDocument(eventId, event);
        } catch (InvalidProtocolBufferException e) {
            throw new RuntimeException("Protobuf deserialization failed", e);
        }
    }
}

/* Developer note by SahilW:
Apache Kafka designed headers as raw byte[]
(key-value pairs of String and byte[])
so the protocol remains completely data-agnostic, fast, and flexible.
*/