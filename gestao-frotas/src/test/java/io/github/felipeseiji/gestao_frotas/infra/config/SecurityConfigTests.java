package io.github.felipeseiji.gestao_frotas.infra.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SecurityConfigTests {
    @Test
    void encodesWithArgon2idAndVerifiesPasswords() {
        var encoder = new SecurityConfig().passwordEncoder();
        String password = "Senha fictícia para teste";
        String hash = encoder.encode(password);

        assertTrue(hash.startsWith("$argon2id$"));
        assertTrue(encoder.matches(password, hash));
        assertFalse(encoder.matches("Outra senha fictícia", hash));
        assertNotEquals(hash, encoder.encode(password));
    }
}
