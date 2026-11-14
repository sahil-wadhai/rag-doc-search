package com.sahil.rag_doc_search.common.security;

public record GatewayUserPrincipal(
        String userId,
        String username
) {}
