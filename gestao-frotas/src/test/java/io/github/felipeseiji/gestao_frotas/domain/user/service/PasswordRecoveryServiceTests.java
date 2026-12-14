package io.github.felipeseiji.gestao_frotas.domain.user.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import io.github.felipeseiji.gestao_frotas.domain.user.dto.request.ResetPasswordRequest;
import io.github.felipeseiji.gestao_frotas.domain.user.model.Role;
import io.github.felipeseiji.gestao_frotas.domain.user.model.User;
import io.github.felipeseiji.gestao_frotas.domain.user.repository.UserRepository;
import io.github.felipeseiji.gestao_frotas.infra.mail.PasswordRecoveryMailSender;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class PasswordRecoveryServiceTests {
    private final UserRepository repository = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final PasswordRecoveryMailSender mail = mock(PasswordRecoveryMailSender.class);
    private final PasswordRecoveryService service = new PasswordRecoveryService(repository, encoder, mail);
    private final User user = new User("Ana", "ana@example.com", "old-hash", Role.USER);
    private final ResetPasswordRequest request = new ResetPasswordRequest(
            "a".repeat(43), "Nova senha fictícia", "Nova senha fictícia");

    @Test
    void sendsRandomTokenButStoresOnlyItsHash() {
        when(mail.isConfigured()).thenReturn(true);
        when(repository.findLockedByEmailIgnoreCase("ana@example.com")).thenReturn(Optional.of(user));
        service.requestReset("ANA@example.com");
        var token = ArgumentCaptor.forClass(String.class);
        verify(mail).sendResetLink(eq("ana@example.com"), token.capture());
        assertEquals(43, token.getValue().length());
        assertEquals(64, user.getPasswordResetTokenHash().length());
        assertNotEquals(token.getValue(), user.getPasswordResetTokenHash());
        assertTrue(user.getPasswordResetExpiresAt().isAfter(Instant.now()));
    }

    @Test
    void unknownEmailDoesNotSendMailOrThrow() {
        when(mail.isConfigured()).thenReturn(true);
        assertDoesNotThrow(() -> service.requestReset("missing@example.com"));
        verify(mail, never()).sendResetLink(anyString(), anyString());
    }

    @Test
    void expiredTokenCannotChangePassword() {
        user.setPasswordResetExpiresAt(Instant.now().minusSeconds(1));
        when(repository.findByPasswordResetTokenHash(anyString())).thenReturn(Optional.of(user));
        assertThrows(ResponseStatusException.class, () -> service.resetPassword(request));
        assertEquals("old-hash", user.getPasswordHash());
        verifyNoInteractions(encoder);
    }

    @Test
    void successfulResetClearsTokenAndPreservesRole() {
        user.setPasswordResetTokenHash("stored-digest");
        user.setPasswordResetExpiresAt(Instant.now().plusSeconds(60));
        when(repository.findByPasswordResetTokenHash(anyString())).thenReturn(Optional.of(user));
        when(encoder.encode(request.password())).thenReturn("new-argon2-hash");
        service.resetPassword(request);
        assertEquals("new-argon2-hash", user.getPasswordHash());
        assertNull(user.getPasswordResetTokenHash());
        assertNull(user.getPasswordResetExpiresAt());
        assertEquals(Role.USER, user.getRole());
        verify(repository).saveAndFlush(user);
    }

    @Test
    void invalidTokenIsRejected() {
        var error = assertThrows(ResponseStatusException.class, () -> service.resetPassword(request));
        assertEquals("Token inválido ou expirado", error.getReason());
        verifyNoInteractions(encoder);
    }

    @Test
    void mismatchedPasswordsAreRejectedBeforeLookup() {
        var mismatch = new ResetPasswordRequest(request.token(), request.password(), "Outra senha fictícia");
        assertThrows(ResponseStatusException.class, () -> service.resetPassword(mismatch));
        verifyNoInteractions(repository, encoder);
    }
}
