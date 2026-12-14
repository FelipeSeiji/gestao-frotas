package io.github.felipeseiji.gestao_frotas.infra.security;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PasswordRecoveryRateLimiter {
    private final Map<String, Window> windows = new HashMap<>();

    public synchronized void check(String key, int limit) {
        Instant now = Instant.now();
        windows.entrySet().removeIf(entry -> !entry.getValue().expiresAt.isAfter(now));
        Window window = windows.get(key);
        if (window == null) {
            if (windows.size() >= 10000) {
                throw limited();
            }
            window = new Window(now.plusSeconds(900));
            windows.put(key, window);
        }
        if (window.count >= limit) {
            throw limited();
        }
        window.count++;
    }

    private ResponseStatusException limited() {
        return new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                "Muitas solicitações. Tente novamente mais tarde");
    }

    private static class Window {
        private final Instant expiresAt;
        private int count;

        private Window(Instant expiresAt) {
            this.expiresAt = expiresAt;
        }
    }
}
