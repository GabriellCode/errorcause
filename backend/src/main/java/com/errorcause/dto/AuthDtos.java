package com.errorcause.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class AuthDtos {

    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank(message = "Nome é obrigatório")
            @Size(min = 2, max = 120, message = "Nome deve ter entre 2 e 120 caracteres")
            String name,

            @NotBlank(message = "E-mail é obrigatório")
            @Email(message = "E-mail inválido")
            String email,

            @NotBlank(message = "Senha é obrigatória")
            @Size(min = 6, max = 100, message = "Senha deve ter no mínimo 6 caracteres")
            String password,

            String clientType
    ) {}

    public record LoginRequest(
            @NotBlank(message = "E-mail é obrigatório")
            @Email(message = "E-mail inválido")
            String email,

            @NotBlank(message = "Senha é obrigatória")
            String password,

            String clientType
    ) {}

    public record UserInfo(
            UUID id,
            String name,
            String email,
            String role,
            String currentJti
    ) {}

    public record AuthResponse(
            String token,
            String jti,
            Instant expiresAt,
            UserInfo user
    ) {}

    public record SessionInfo(
            String jti,
            String clientType,
            Instant issuedAt,
            Instant expiresAt,
            boolean current
    ) {}
}
