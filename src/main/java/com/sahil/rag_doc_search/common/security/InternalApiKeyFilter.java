package com.sahil.rag_doc_search.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
public class InternalApiKeyFilter extends OncePerRequestFilter {

    @Value("${internal.api.key}")
    private String expectedInternalKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        //Extracting Header injected by gateway
        String inboundApiKey = request.getHeader("X-Internal-Api-Key");
        String userId = request.getHeader("X-userid");
        String username = request.getHeader("X-username");
        String authoritiesHeader = request.getHeader("X-authorities");

        // Validate Internal API KEY
        if (!StringUtils.hasText(inboundApiKey) || !inboundApiKey.equals(expectedInternalKey)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Unauthorized: Missing or invalid Internal API Key\"}");
            return;
        }

        // Reject request if a user context is intended but username is missing
        if (StringUtils.hasText(userId) && !StringUtils.hasText(username)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Bad Request: Missing X-username header for authenticated request\"}");
            return;
        }

        if (StringUtils.hasText(userId)) {
            List<SimpleGrantedAuthority> authorities = parseAuthorities(authoritiesHeader);
            GatewayUserPrincipal principal = new GatewayUserPrincipal(userId, username);
            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            principal,
                            null,
                            authorities
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        System.out.println(request.getRequestURL().toString());
        filterChain.doFilter(request, response);
    }

    private List<SimpleGrantedAuthority> parseAuthorities(String authoritiesHeader){

        if (!StringUtils.hasText(authoritiesHeader)){
            return List.of();
        }

        return Arrays.stream(authoritiesHeader.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(SimpleGrantedAuthority::new)
                .toList();
    }

}

