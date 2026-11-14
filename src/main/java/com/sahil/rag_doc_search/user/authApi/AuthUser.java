package com.sahil.rag_doc_search.user.authApi;

import com.sahil.rag_doc_search.common.datatype.SystemRole;
import lombok.Builder;

import java.util.UUID;

@Builder
public record AuthUser(
    UUID id,
    String username,
    String passwordHash,
    SystemRole role
){}
