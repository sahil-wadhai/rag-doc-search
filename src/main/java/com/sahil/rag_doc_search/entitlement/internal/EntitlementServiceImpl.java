package com.sahil.rag_doc_search.entitlement.internal;

import com.sahil.rag_doc_search.entitlement.api.EntitlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class EntitlementServiceImpl implements EntitlementService {

    private final CategoryRepository categoryRepository;
    public boolean existsById(UUID id) {
        return categoryRepository.existsById(id);
    }

    public Optional<UUID> findIdByName(String name) {
        return categoryRepository.findByName(name).map(Category::getId);
    }

}
