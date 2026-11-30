package com.sahil.rag_doc_search.chunking.internal;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

@Slf4j
@Service
public class OllamaEmbeddingService {

    private final RestClient ollamaRestClient;
    private final String embeddingModel;

    public OllamaEmbeddingService(
            RestClient.Builder builder,
            @Value("${ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${ollama.embedding-model:nomic-embed-text}") String embeddingModel
    ) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(120));

        this.ollamaRestClient = builder
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
        this.embeddingModel = embeddingModel;
    }

    public List<float[]> embedBatch(List<String> texts) {
        OllamaEmbedRequest request = new OllamaEmbedRequest(embeddingModel, texts);

        OllamaEmbedResponse response = ollamaRestClient.post()
                .uri("/api/embed")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(OllamaEmbedResponse.class);

        if (response == null || response.embeddings() == null || response.embeddings().size() != texts.size()) {
            throw new IllegalStateException("Invalid or mismatched embedding response from Ollama");
        }

        return response.embeddings();
    }
}

