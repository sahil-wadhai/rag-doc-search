package com.sahil.rag_doc_search.user.web.dto;

import com.sahil.rag_doc_search.common.datatype.SystemRole;
import lombok.Builder;

import java.util.UUID;


@Builder
public record UserResponseDTO(
        UUID id,
        String fullName,
        String username,
        String email,
        SystemRole role
) {}
