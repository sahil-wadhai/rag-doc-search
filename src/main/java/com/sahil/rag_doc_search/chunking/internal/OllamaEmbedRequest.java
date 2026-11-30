package com.sahil.rag_doc_search.chunking.internal;

import java.util.List;

public record OllamaEmbedRequest(
        String model,
        List<String> input
) {}