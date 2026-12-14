package io.github.felipeseiji.gestao_frotas.domain.user.controller;

import io.github.felipeseiji.gestao_frotas.domain.user.dto.request.ForgotPasswordRequest;
import io.github.felipeseiji.gestao_frotas.domain.user.dto.request.ResetPasswordRequest;
import io.github.felipeseiji.gestao_frotas.domain.user.service.PasswordRecoveryService;
import io.github.felipeseiji.gestao_frotas.infra.security.PasswordRecoveryRateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/password")
@RequiredArgsConstructor
public class PasswordRecoveryController {
    private final PasswordRecoveryService service;
    private final PasswordRecoveryRateLimiter rateLimiter;

    @PostMapping("/forgot")
    public ResponseEntity<Map<String, String>> forgot(@Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest servletRequest) {
        rateLimiter.check("forgot-global", 100);
        rateLimiter.check("forgot-ip:" + servletRequest.getRemoteAddr(), 10);
        rateLimiter.check("forgot-email:" + request.email().strip().toLowerCase(Locale.ROOT), 3);
        try {
            service.requestReset(request.email());
        } catch (TaskRejectedException exception) {
            // A resposta não revela informações sobre a conta ou a fila interna.
        }
        return ResponseEntity.accepted().body(Map.of("message",
                "Se o e-mail estiver cadastrado, você receberá instruções para recuperar a senha"));
    }

    @PostMapping("/reset")
    public ResponseEntity<Void> reset(@Valid @RequestBody ResetPasswordRequest request,
            HttpServletRequest servletRequest) {
        rateLimiter.check("reset-global", 100);
        rateLimiter.check("reset-ip:" + servletRequest.getRemoteAddr(), 20);
        service.resetPassword(request);
        return ResponseEntity.noContent().build();
    }
}
