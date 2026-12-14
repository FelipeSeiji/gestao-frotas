package io.github.felipeseiji.gestao_frotas.domain.user.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import io.github.felipeseiji.gestao_frotas.domain.user.dto.request.UpdateUserRequest;
import io.github.felipeseiji.gestao_frotas.domain.user.model.Role;
import io.github.felipeseiji.gestao_frotas.domain.user.model.User;
import io.github.felipeseiji.gestao_frotas.domain.user.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class UserCommandServiceTests {
    private final UserRepository repository = mock(UserRepository.class);
    private final UserCommandService service = new UserCommandService(repository, mock(PasswordEncoder.class));
    private final UUID id = UUID.randomUUID();

    @Test
    void preventsDeletingLastAdministrator() {
        User admin = user(Role.ADMINISTRATOR);
        when(repository.findByRoleOrderById(Role.ADMINISTRATOR)).thenReturn(List.of(admin));
        when(repository.findById(id)).thenReturn(Optional.of(admin));
        var error = assertThrows(ResponseStatusException.class, () -> service.delete(id));
        assertEquals(409, error.getStatusCode().value());
        verify(repository, never()).delete(any());
    }

    @Test
    void preventsDemotingLastAdministrator() {
        User admin = user(Role.ADMINISTRATOR);
        when(repository.findByRoleOrderById(Role.ADMINISTRATOR)).thenReturn(List.of(admin));
        when(repository.findById(id)).thenReturn(Optional.of(admin));
        assertThrows(ResponseStatusException.class, () -> service.update(id,
                new UpdateUserRequest("Ana", "ana@example.com", Role.USER)));
        assertEquals(Role.ADMINISTRATOR, admin.getRole());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsEmailUsedByAnotherUser() {
        when(repository.findById(id)).thenReturn(Optional.of(user(Role.USER)));
        when(repository.existsByEmailIgnoreCaseAndIdNot("other@example.com", id)).thenReturn(true);
        var error = assertThrows(ResponseStatusException.class, () -> service.update(id,
                new UpdateUserRequest("Ana", "OTHER@example.com", Role.USER)));
        assertEquals(409, error.getStatusCode().value());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void updatesProfileWithoutChangingPasswordHash() {
        User user = user(Role.USER);
        when(repository.findById(id)).thenReturn(Optional.of(user));
        when(repository.saveAndFlush(user)).thenReturn(user);
        var response = service.update(id, new UpdateUserRequest("Ana Maria", "ANA@example.com", Role.MANAGER));
        assertEquals("ana@example.com", response.email());
        assertEquals(Role.MANAGER, response.role());
        assertEquals("dummy-hash", user.getPasswordHash());
    }

    @Test
    void deletesOrdinaryUser() {
        User user = user(Role.USER);
        when(repository.findById(id)).thenReturn(Optional.of(user));
        service.delete(id);
        verify(repository).delete(user);
        verify(repository).flush();
    }

    @Test
    void returnsNotFoundForMissingUser() {
        var error = assertThrows(ResponseStatusException.class, () -> service.delete(id));
        assertEquals(404, error.getStatusCode().value());
        verify(repository, never()).delete(any());
    }

    private User user(Role role) {
        return new User("Ana", "ana@example.com", "dummy-hash", role);
    }
}
