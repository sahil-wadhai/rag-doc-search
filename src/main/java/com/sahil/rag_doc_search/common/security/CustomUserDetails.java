package com.sahil.rag_doc_search.common.security;

import org.springframework.security.core.GrantedAuthority;
import java.util.Collection;
import java.util.UUID;

// Extend Spring Security's built-in User class directly
public class CustomUserDetails extends org.springframework.security.core.userdetails.User {

    private final UUID userId;

    public CustomUserDetails(UUID userId, String username, String password, Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.userId = userId;
    }

    public UUID getId() {
        return this.userId;
    }
}

