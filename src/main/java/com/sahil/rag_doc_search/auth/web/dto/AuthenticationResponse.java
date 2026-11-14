package com.sahil.rag_doc_search.auth.web.dto;


public record AuthenticationResponse(
    String status,     // Populated with "refreshed"
    String accessToken  // Populated with your new token string
){}

