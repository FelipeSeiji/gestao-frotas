package io.github.felipeseiji.gestao_frotas.domain.user.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank(message = "O token é obrigatório")
        @Pattern(regexp = "[A-Za-z0-9_-]{43}", message = "Token inválido") String token,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 15, max = 128, message = "A senha deve conter entre 15 e 128 caracteres") String password,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank(message = "A confirmação da senha é obrigatória")
        @Size(min = 15, max = 128, message = "A confirmação deve conter entre 15 e 128 caracteres") String passwordConfirmation
) {
    @Override
    public String toString() {
        return "ResetPasswordRequest[DADOS OCULTOS]";
    }
}
