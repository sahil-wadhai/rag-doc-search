package com.sahil.rag_doc_search.entitlement.api;

import java.util.Optional;
import java.util.UUID;

public interface EntitlementService{

    boolean existsById(UUID id);

    Optional<UUID> findIdByName(String name);
}
