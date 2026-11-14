package com.sahil.rag_doc_search.document.internal;

import com.sahil.rag_doc_search.common.datatype.document.EventStatus;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="outbox_event")
@Builder
@Getter
@Setter
public class OutboxEvent{
    @Id
    private UUID id;

    @Column(name="aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column(nullable = false)
    private String type;

    @JdbcTypeCode(Types.BINARY)
    @Column(name = "payload", nullable = false)
    private byte[] payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    @Column(nullable = false)
    private final LocalDateTime createdAt = LocalDateTime.now();
}
