package io.github.felipeseiji.gestao_frotas.domain.user.service;

import io.github.felipeseiji.gestao_frotas.domain.user.dto.request.ResetPasswordRequest;
import io.github.felipeseiji.gestao_frotas.domain.user.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import io.github.felipeseiji.gestao_frotas.infra.mail.PasswordRecoveryMailSender;

@Service
@RequiredArgsConstructor
public class PasswordRecoveryService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordRecoveryMailSender mailSender;
    private final SecureRandom random = new SecureRandom();

    @Async("passwordRecoveryExecutor")
    @Transactional
    public void requestReset(String email) {
        if (!mailSender.isConfigured()) {
            return;
        }
        userRepository.findLockedByEmailIgnoreCase(email.strip().toLowerCase(Locale.ROOT))
                .ifPresent(user -> {
                    byte[] bytes = new byte[32];
                    random.nextBytes(bytes);
                    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                    user.setPasswordResetTokenHash(digest(token));
                    user.setPasswordResetExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES));
                    userRepository.saveAndFlush(user);
                    mailSender.sendResetLink(user.getEmail(), token);
                });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.password().equals(request.passwordConfirmation())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "As senhas não coincidem");
        }
        var user = userRepository.findByPasswordResetTokenHash(digest(request.token()))
                .orElseThrow(this::invalidToken);
        if (user.getPasswordResetExpiresAt() == null
                || !user.getPasswordResetExpiresAt().isAfter(Instant.now())) {
            throw invalidToken();
        }
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setPasswordResetTokenHash(null);
        user.setPasswordResetExpiresAt(null);
        userRepository.saveAndFlush(user);
    }

    private ResponseStatusException invalidToken() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token inválido ou expirado");
    }

    private String digest(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Algoritmo de hash indisponível", exception);
        }
    }
}
