package com.aeromaint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password) {}

    public record LoginResponse(
            String token,
            String tokenType,
            long expiresInMs,
            UserDto user) {}

    public record UserDto(
            Long id,
            String username,
            String fullName,
            String email,
            String role,
            Long organizationId,
            String organizationName,
            boolean enabled,
            LocalDateTime lastLoginAt) {}

    public record CreateUserRequest(
            @NotBlank @Size(max = 80) String username,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotBlank String fullName,
            @NotNull String role) {}

    public record UpdateUserRequest(
            @Email String email,
            String fullName,
            String role,
            Boolean enabled) {}

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 100) String newPassword) {}
}
