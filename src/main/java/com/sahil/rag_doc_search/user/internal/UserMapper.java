package com.sahil.rag_doc_search.user.internal;

import com.sahil.rag_doc_search.user.web.dto.UserRequestDTO;
import com.sahil.rag_doc_search.user.web.dto.UserResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
interface UserMapper {
    UserResponseDTO toDto(User user);
    User toEntity(UserRequestDTO userDTO);
}

