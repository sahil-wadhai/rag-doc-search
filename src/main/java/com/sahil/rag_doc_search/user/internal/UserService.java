package com.sahil.rag_doc_search.user.internal;

import com.sahil.rag_doc_search.user.web.dto.UserRequestDTO;
import com.sahil.rag_doc_search.user.web.dto.UserResponseDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface UserService{
    Page<UserResponseDTO> getAllUsers(int page, int size, String sortBy, String sortDir);

    UserResponseDTO getUserByUsername(String username);

    UserResponseDTO saveUser(UserRequestDTO user);

    void deleteUser(String username);

    Long getUserIdByUsername(String username);

    String getUserName(Long userId);
}
