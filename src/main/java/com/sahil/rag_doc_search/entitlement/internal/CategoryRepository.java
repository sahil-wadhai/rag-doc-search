package com.sahil.rag_doc_search.entitlement.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID>{
    Optional<Category> findByName(String name);
    boolean existsByName(String name);
    int deleteByName(String name);
}
