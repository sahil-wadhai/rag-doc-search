package com.sahil.rag_doc_search.document.internal;

import com.sahil.rag_doc_search.contracts.category.grpc.CategoryServiceGrpc;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;

@Configuration
public class GrpcConfig{
    @Bean
    CategoryServiceGrpc.CategoryServiceBlockingStub categoryServiceStub(@NonNull GrpcChannelFactory channels) {
        return CategoryServiceGrpc.newBlockingStub(
                channels.createChannel("entitlement-service")
        );
    }
}
