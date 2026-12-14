package io.github.felipeseiji.gestao_frotas.domain.user.service;

import io.github.felipeseiji.gestao_frotas.domain.user.dto.request.CreateUserRequest;
import io.github.felipeseiji.gestao_frotas.domain.user.dto.request.UpdateUserRequest;
import io.github.felipeseiji.gestao_frotas.domain.user.dto.response.UserResponse;
import io.github.felipeseiji.gestao_frotas.domain.user.model.Role;
import io.github.felipeseiji.gestao_frotas.domain.user.model.User;
import io.github.felipeseiji.gestao_frotas.domain.user.repository.UserRepository;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class UserCommandService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse create(CreateUserRequest request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O e-mail já está cadastrado");
        }

        User user = new User(request.name().strip(), email,
                passwordEncoder.encode(request.password()), Role.USER);
        try {
            return toResponse(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não foi possível cadastrar o usuário por conflito nos dados");
        }
    }

    public UserResponse update(UUID id, UpdateUserRequest request) {
        int administratorCount = userRepository.findByRoleOrderById(Role.ADMINISTRATOR).size();
        User user = findUser(id);
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O e-mail já está cadastrado");
        }
        if (user.getRole() == Role.ADMINISTRATOR && request.role() != Role.ADMINISTRATOR) {
            ensureAnotherAdministrator(administratorCount);
        }
        user.setName(request.name().strip());
        if (!user.getEmail().equals(email)) {
            user.setPasswordResetTokenHash(null);
            user.setPasswordResetExpiresAt(null);
        }
        user.setEmail(email);
        user.setRole(request.role());
        return toResponse(userRepository.saveAndFlush(user));
    }

    public void delete(UUID id) {
        int administratorCount = userRepository.findByRoleOrderById(Role.ADMINISTRATOR).size();
        User user = findUser(id);
        if (user.getRole() == Role.ADMINISTRATOR) {
            ensureAnotherAdministrator(administratorCount);
        }
        userRepository.delete(user);
        userRepository.flush();
    }

    private User findUser(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Usuário não encontrado"));
    }

    private void ensureAnotherAdministrator(int administratorCount) {
        if (administratorCount <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A empresa deve manter pelo menos um administrador");
        }
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
