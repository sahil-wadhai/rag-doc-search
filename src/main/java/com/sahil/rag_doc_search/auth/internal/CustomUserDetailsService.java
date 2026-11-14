package com.sahil.rag_doc_search.auth.internal;

import com.sahil.rag_doc_search.common.security.CustomUserDetails;
import com.sahil.rag_doc_search.user.authApi.AuthUser;
import com.sahil.rag_doc_search.user.authApi.AuthUserProviderService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
class CustomUserDetailsService implements UserDetailsService {

    private final AuthUserProviderService authUserProviderService;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AuthUser user = authUserProviderService.findAuthUser(username);
        if(user==null) throw new UsernameNotFoundException("User not found: "+username);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + user.role().name());
        return new CustomUserDetails(
                user.id(),
                user.username(),
                user.passwordHash(),
                List.of(authority)
        );
    }

}

