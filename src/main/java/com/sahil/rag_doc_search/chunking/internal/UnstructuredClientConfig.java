package com.sahil.rag_doc_search.chunking.internal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class UnstructuredClientConfig {

    @Bean
    public RestClient unstructuredRestClient(
            RestClient.Builder builder,
            @Value("${unstructured.base-url}") String baseUrl,
            @Value("${unstructured.connect-timeout-seconds:10}") int connectTimeoutSec,
            @Value("${unstructured.read-timeout-seconds:300}") int readTimeoutSec
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(connectTimeoutSec));
        requestFactory.setReadTimeout(Duration.ofSeconds(readTimeoutSec));

        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}

