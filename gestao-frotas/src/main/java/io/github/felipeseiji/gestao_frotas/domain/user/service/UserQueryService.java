package io.github.felipeseiji.gestao_frotas.domain.user.service;

import io.github.felipeseiji.gestao_frotas.domain.user.dto.response.UserResponse;
import io.github.felipeseiji.gestao_frotas.domain.user.model.User;
import io.github.felipeseiji.gestao_frotas.domain.user.repository.UserRepository;
import java.util.UUID;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class UserQueryService {
    private final UserRepository userRepository;

    public Page<UserResponse> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toResponse);
    }

    public UserResponse findById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário não encontrado"));
        return toResponse(user);
    }

    public UserResponse findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email.strip().toLowerCase(Locale.ROOT))
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário não encontrado"));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
