package com.sahil.rag_doc_search.user.web;

import com.sahil.rag_doc_search.common.security.GatewayUserPrincipal;
import com.sahil.rag_doc_search.user.web.dto.UserRequestDTO;
import com.sahil.rag_doc_search.user.web.dto.UserResponseDTO;
import com.sahil.rag_doc_search.user.internal.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/user")
public class UserController{

    private final UserService userService;

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserResponseDTO>> demo(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ){
        Page<UserResponseDTO> paginatedUsers = userService.getAllUsers(page, size, sortBy, sortDir);

        if (paginatedUsers.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(paginatedUsers, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<UserResponseDTO> getUser(@AuthenticationPrincipal GatewayUserPrincipal user) {
        UserResponseDTO userInfo = userService.getUserByUsername(user.username());
        return new ResponseEntity<>(userInfo, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO userRequest){
        UserResponseDTO createdUser = userService.saveUser(userRequest);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED); // 201
    }
}