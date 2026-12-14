package io.github.felipeseiji.gestao_frotas.infra.security;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class PasswordRecoveryRateLimiterTests {
    @Test
    void blocksExcessiveRequestsWithoutBlockingOtherKeys() {
        var limiter = new PasswordRecoveryRateLimiter();
        limiter.check("account-a", 1);
        var error = assertThrows(ResponseStatusException.class, () -> limiter.check("account-a", 1));
        assertEquals(429, error.getStatusCode().value());
        assertDoesNotThrow(() -> limiter.check("account-b", 1));
    }
}
