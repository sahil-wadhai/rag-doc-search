package com.sahil.rag_doc_search.chunking.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pgvector.PGvector;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class DocumentChunkRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    private static final String UPSERT_SQL = """
            INSERT INTO document_chunks (
                document_id, file_name, chunk_index, page_number, content, metadata, embedding
            ) VALUES (?, ?, ?, ?, ?, ?::jsonb, ?)
            ON CONFLICT (document_id, chunk_index)
            DO UPDATE SET
                file_name   = EXCLUDED.file_name,
                page_number = EXCLUDED.page_number,
                content     = EXCLUDED.content,
                metadata    = EXCLUDED.metadata,
                embedding   = EXCLUDED.embedding
            """;

    public void batchUpsert(List<ChunkRecord> chunks) {
        jdbcTemplate.batchUpdate(UPSERT_SQL, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                ChunkRecord chunk = chunks.get(i);
                ps.setString(1, chunk.documentId());
                ps.setString(2, chunk.fileName());
                ps.setInt(3, chunk.chunkIndex());

                if (chunk.pageNumber() != null) {
                    ps.setInt(4, chunk.pageNumber());
                } else {
                    ps.setNull(4, Types.INTEGER);
                }

                ps.setString(5, chunk.content());
                ps.setString(6, toJson(chunk.metadata()));
                ps.setObject(7, new PGvector(chunk.embedding()));
            }

            @Override
            public int getBatchSize() {
                return chunks.size();
            }
        });
    }

    public void deleteByDocumentId(String documentId) {
        jdbcTemplate.update("DELETE FROM document_chunks WHERE document_id = ?", documentId);
    }

    private String toJson(Object metadata) {
        try {
            return objectMapper.writeValueAsString(metadata != null ? metadata : java.util.Map.of());
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}

