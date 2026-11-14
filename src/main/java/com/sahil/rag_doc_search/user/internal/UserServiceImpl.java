package com.sahil.rag_doc_search.user.internal;

import com.sahil.rag_doc_search.common.datatype.SystemRole;
import com.sahil.rag_doc_search.user.authApi.AuthUser;
import com.sahil.rag_doc_search.user.authApi.AuthUserProviderService;
import com.sahil.rag_doc_search.user.web.dto.UserRequestDTO;
import com.sahil.rag_doc_search.user.web.dto.UserResponseDTO;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
class UserServiceImpl implements UserService, AuthUserProviderService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public Page<UserResponseDTO> getAllUsers(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();

        // Create page configuration
        Pageable pageable = PageRequest.of(page, size, sort);

        // Fetch paginated database entity page
        Page<User> userEntityPage = userRepository.findAll(pageable);

        return userEntityPage.map(user -> userMapper.toDto(user));
    }

    @Override
    public UserResponseDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not present with username: "+username));

        return userMapper.toDto(user);
    }

    @Override
    public UserResponseDTO saveUser(UserRequestDTO userRequest) {
        User user = userMapper.toEntity(userRequest);
        user.setPassword(passwordEncoder.encode(userRequest.password()));
        user.setRole(SystemRole.USER);
        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }

    @Override
    public void deleteUser(String username) {

    }

    @Override
    public Long getUserIdByUsername(String username) {
        return 0L;
    }

    @Override
    public String getUserName(Long userId) {
        return "";
    }

    @Override
    public AuthUser findAuthUser(String username) {
        AuthUser authUser = userRepository.findByUsername(username)
                .map(user->{
                    return AuthUser.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .role(user.getRole())
                            .passwordHash(user.getPassword())
                            .build();
                }).orElseThrow(()->new UsernameNotFoundException("User not found "+username));
        return authUser;
    }
}
