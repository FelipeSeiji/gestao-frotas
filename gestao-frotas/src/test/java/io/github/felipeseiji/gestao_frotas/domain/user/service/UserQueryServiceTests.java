package io.github.felipeseiji.gestao_frotas.domain.user.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import io.github.felipeseiji.gestao_frotas.domain.user.model.Role;
import io.github.felipeseiji.gestao_frotas.domain.user.model.User;
import io.github.felipeseiji.gestao_frotas.domain.user.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class UserQueryServiceTests {
    private final UserRepository repository = mock(UserRepository.class);
    private final UserQueryService service = new UserQueryService(repository);

    @Test
    void findsUserByNormalizedEmail() {
        when(repository.findByEmailIgnoreCase("ana@example.com"))
                .thenReturn(Optional.of(new User("Ana", "ana@example.com", "dummy-hash", Role.USER)));
        var response = service.findByEmail(" ANA@example.com ");
        assertEquals("Ana", response.name());
        assertEquals("ana@example.com", response.email());
    }

    @Test
    void missingEmailReturnsNotFound() {
        var error = assertThrows(ResponseStatusException.class, () -> service.findByEmail("missing@example.com"));
        assertEquals(404, error.getStatusCode().value());
    }
}
