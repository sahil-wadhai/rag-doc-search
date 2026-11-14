package com.sahil.rag_doc_search.entitlement.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CategoryPermissionRepository extends JpaRepository<CategoryPermission, Long> {
    List<CategoryPermission> findByUserGroupId(UUID userGroupId);
    List<CategoryPermission> findByUserGroupIdAndCategory_Id(UUID userGroupId, UUID categoryId);
    List<CategoryPermission> findByUserGroupIdAndRole(UUID userGroupId, Role role);
}
