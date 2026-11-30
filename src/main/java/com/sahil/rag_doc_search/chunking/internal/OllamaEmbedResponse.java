package com.sahil.rag_doc_search.chunking.internal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OllamaEmbedResponse(
        String model,
        List<float[]> embeddings
) {}
