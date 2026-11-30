package com.sahil.rag_doc_search.chunking.internal;

import com.sahil.rag_doc_search.contracts.document.DocumentCreated;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.core.io.Resource;
import org.springframework.core.io.InputStreamResource;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentIngestionService{
    // Chunking parameters (~512 tokens per chunk, ~15% overlap)
    private static final int CHUNK_SIZE = 2000;
    private static final int CHUNK_OVERLAP = 300;
    private static final int EMBEDDING_BATCH_SIZE = 32;

    private final RestClient unstructuredRestClient;
    private final MinioClient minioClient;
    private final OllamaEmbeddingService ollamaEmbeddingService;
    private final DocumentChunkRepository documentChunkRepository;

    public void ingestDocument(String eventId, DocumentCreated documentCreatedEvent){
        String documentId = documentCreatedEvent.getDocumentId();
        String fileName = documentCreatedEvent.getFileName();
        String objectKey = documentCreatedEvent.getStorageObjectKey();
        String bucketName = documentCreatedEvent.getStorageBucket();

        // Stream directly from MinIO -> Unstructured without loading the file into JVM RAM
        try (InputStream minioStream = openMinioStream(bucketName, objectKey)) {

            Resource fileResource = new NamedInputStreamResource(minioStream, fileName);
            List<UnstructuredElement> chunks = callUnstructuredApi(fileResource, "auto");

            log.info("Received {} chunks from Unstructured for docId={}", chunks.size(), documentId);

            for (int startIdx = 0; startIdx < chunks.size(); startIdx += EMBEDDING_BATCH_SIZE) {
                int endIdx = Math.min(startIdx + EMBEDDING_BATCH_SIZE, chunks.size());
                List<UnstructuredElement> batch = chunks.subList(startIdx, endIdx);

                processAndPersistBatch(documentId, fileName, startIdx, batch);
            }

            log.info("Completed ingestion for docId={}", documentId);

        } catch (Exception e) {
            log.error("Failed to ingest document | eventId={} | docId={}", eventId, documentId, e);
            throw new RuntimeException("Document ingestion failed for " + documentId, e);
        }
    }

    private InputStream openMinioStream(String bucketName, String objectKey) throws Exception {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectKey)
                        .build()
        );
    }

    private List<UnstructuredElement> callUnstructuredApi(Resource fileResource, String strategy) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("files", fileResource);
        body.add("strategy", strategy); // "auto", "fast", or "hi_res"
        body.add("chunking_strategy", "by_title");
        body.add("max_characters", String.valueOf(CHUNK_SIZE));
        body.add("overlap", String.valueOf(CHUNK_OVERLAP));
        body.add("overlap_all", "true");

        UnstructuredElement[] response = unstructuredRestClient.post()
                .uri("/general/v0/general")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(UnstructuredElement[].class);

        if (response == null) {
            return List.of();
        }

        return Arrays.stream(response)
                .filter(el -> el.text() != null && !el.text().isBlank())
                .toList();
    }

    private void processAndPersistBatch(
            String documentId,
            String fileName,
            int baseChunkIndex,
            List<UnstructuredElement> batch
    ) {
        List<String> texts = batch.stream()
                .map(element -> element.text())
                .toList();

        // Single batch call to local Ollama for up to 32 chunks
        List<float[]> vectors = ollamaEmbeddingService.embedBatch(texts);

        List<ChunkRecord> records = new ArrayList<>(batch.size());
        for (int i = 0; i < batch.size(); i++) {
            UnstructuredElement element = batch.get(i);
            Map<String, Object> metadata = element.metadata() != null ? element.metadata() : Map.of();
            Integer pageNumber = extractPageNumber(metadata);

            records.add(new ChunkRecord(
                    documentId,
                    fileName,
                    baseChunkIndex + i,
                    pageNumber,
                    element.text(),
                    metadata,
                    vectors.get(i)
            ));
        }
        documentChunkRepository.batchUpsert(records);
    }

    private Integer extractPageNumber(Map<String, Object> metadata) {
        Object pageObj = metadata.get("page_number");
        if (pageObj instanceof Number num) {
            return num.intValue();
        }
        return null;
    }

    private static class NamedInputStreamResource extends InputStreamResource {
        private final String filename;

        public NamedInputStreamResource(InputStream inputStream, String filename) {
            super(inputStream);
            this.filename = filename;
        }

        @Override
        public String getFilename() {
            return this.filename;
        }

        @Override
        public long contentLength() {
            return -1;
        }
    }
}
