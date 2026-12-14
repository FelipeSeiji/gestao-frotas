package io.github.felipeseiji.gestao_frotas.domain.user.dto.response;

import io.github.felipeseiji.gestao_frotas.domain.user.model.Role;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        Role role
) {
}
