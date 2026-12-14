package io.github.felipeseiji.gestao_frotas.domain.user.dto.request;

import io.github.felipeseiji.gestao_frotas.domain.user.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 1, max = 255, message = "O nome deve conter entre 1 e 255 caracteres")
        @Pattern(regexp = "^[\\p{L}\\p{M}]+(?:[ '\u2019-][\\p{L}\\p{M}]+)*$",
                message = "O nome deve conter apenas letras, espaços, apóstrofos ou hífens")
        String name,
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O e-mail deve ser válido")
        @Size(min = 1, max = 255, message = "O e-mail deve conter entre 1 e 255 caracteres")
        String email,
        @NotNull(message = "O perfil é obrigatório")
        Role role
) {
}
