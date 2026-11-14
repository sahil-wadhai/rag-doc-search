package com.sahil.rag_doc_search.auth.web;

import com.sahil.rag_doc_search.common.security.CustomUserDetails;
import com.sahil.rag_doc_search.auth.internal.JwtService;
import com.sahil.rag_doc_search.auth.web.dto.AuthenticationResponse;
import com.sahil.rag_doc_search.auth.web.dto.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@AllArgsConstructor
@RequestMapping("/auth")
@RestController
public class AuthController {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> loginUser(@Valid @RequestBody LoginRequest loginRequest){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        assert userDetails != null;
        String userId = String.valueOf(userDetails.getId());
        String username = userDetails.getUsername();
        String token = jwtService.generateToken(
                userId,
                username,
                authentication.getAuthorities()
        );
        return new ResponseEntity<>(new AuthenticationResponse("success", token), HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<String> refreshToken(HttpServletRequest request){
        String forwardedPrefix = request.getHeader("X-Gateway-Prefix");
        return new ResponseEntity<>(forwardedPrefix, HttpStatus.OK);
    }
}
