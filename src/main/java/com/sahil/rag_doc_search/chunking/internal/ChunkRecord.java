package com.sahil.rag_doc_search.chunking.internal;

import java.util.Map;

public record ChunkRecord(
        String documentId,
        String fileName,
        int chunkIndex,
        Integer pageNumber,
        String content,
        Map<String, Object> metadata,
        float[] embedding
) {}

