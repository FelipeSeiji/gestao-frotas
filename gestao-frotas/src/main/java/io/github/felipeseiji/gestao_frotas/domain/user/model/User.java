package io.github.felipeseiji.gestao_frotas.domain.user.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@RequiredArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 1, max = 255, message = "O nome deve conter entre 1 e 255 caracteres")
    @Pattern(regexp = "^[\\p{L}\\p{M}]+(?:[ '\u2019-][\\p{L}\\p{M}]+)*$",
            message = "O nome deve conter apenas letras, espaços, apóstrofos ou hífens")
    @Column(nullable = false, length = 255)
    @NonNull
    private String name;

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "O e-mail deve ser válido")
    @Size(min = 1, max = 255, message = "O e-mail deve conter entre 1 e 255 caracteres")
    @Column(nullable = false, unique = true, length = 255)
    @NonNull
    private String email;

    @JsonIgnore
    @NotBlank(message = "O hash da senha é obrigatório")
    @Size(min = 1, max = 255, message = "O hash da senha deve conter entre 1 e 255 caracteres")
    @Column(name = "password_hash", nullable = false, length = 255)
    @NonNull
    private String passwordHash;

    @NotNull(message = "O perfil é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @NonNull
    private Role role;

    @JsonIgnore
    @Column(name = "password_reset_token_hash", unique = true, length = 64)
    private String passwordResetTokenHash;

    @JsonIgnore
    @Column(name = "password_reset_expires_at")
    private Instant passwordResetExpiresAt;
}
