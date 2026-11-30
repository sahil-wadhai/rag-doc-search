package com.sahil.rag_doc_search.chunking.internal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UnstructuredElement(
        String type,
        @JsonProperty("element_id") String elementId,
        String text,
        Map<String, Object> metadata
) {}

