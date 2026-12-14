package io.github.felipeseiji.gestao_frotas.domain.user.controller;

import io.github.felipeseiji.gestao_frotas.domain.user.dto.request.CreateUserRequest;
import io.github.felipeseiji.gestao_frotas.domain.user.dto.request.UpdateUserRequest;
import io.github.felipeseiji.gestao_frotas.domain.user.dto.response.UserResponse;
import io.github.felipeseiji.gestao_frotas.domain.user.service.UserCommandService;
import io.github.felipeseiji.gestao_frotas.domain.user.service.UserQueryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserCommandService userCommandService;
    private final UserQueryService userQueryService;

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = userCommandService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public Page<UserResponse> findAll(@PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return userQueryService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable UUID id) {
        return userQueryService.findById(id);
    }

    @GetMapping("/by-email")
    public UserResponse findByEmail(@RequestParam @NotBlank(message = "O e-mail é obrigatório")
            @Email(message = "O e-mail deve ser válido")
            @Size(max = 255, message = "O e-mail deve conter até 255 caracteres") String email) {
        return userQueryService.findByEmail(email);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request) {
        return userCommandService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userCommandService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
