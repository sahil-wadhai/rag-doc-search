package com.sahil.rag_doc_search.entitlement.api;

import com.sahil.rag_doc_search.contracts.category.grpc.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.grpc.server.service.GrpcService;

import java.util.Optional;
import java.util.UUID;

@GrpcService
@RequiredArgsConstructor
public class EntitlementGrpc extends CategoryServiceGrpc.CategoryServiceImplBase{
    private final EntitlementService entitlementService;

    @Override
    public void checkCategoryExists(CategoryExistsRequest request, StreamObserver<CategoryExistsResponse> responseObserver) {
        try {
            UUID parentId = UUID.fromString(request.getCategoryId());
            boolean exists = entitlementService.existsById(parentId);

            responseObserver.onNext(
                    CategoryExistsResponse.newBuilder()
                    .setExists(exists)
                    .build()
            );
            responseObserver.onCompleted();
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid UUID format: " + request.getCategoryId())
                    .asRuntimeException());
        }
    }

    @Override
    public void checkCategoryExistsByName(CategoryExistsByNameRequest request, StreamObserver<CategoryExistsByNameResponse> responseObserver) {
        String name = request.getName();
        if (name == null || name.isBlank()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Parent name must not be blank")
                    .asRuntimeException());
            return;
        }

        Optional<UUID> categoryId = entitlementService.findIdByName(name);

        CategoryExistsByNameResponse.Builder responseBuilder = CategoryExistsByNameResponse.newBuilder()
                .setExists(categoryId.isPresent());

        categoryId.ifPresent(c -> responseBuilder.setCategoryId(c.toString()));

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }
}
