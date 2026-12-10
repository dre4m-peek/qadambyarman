package com.qadam.dto;

import com.qadam.engine.Model.EducationLevel;
import com.qadam.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/** Request and response shapes of /api/auth and /api/users (the entity User is never sent directly). */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 60) String firstName,
            @NotBlank @Size(max = 60) String lastName,
            @NotBlank @Email @Size(max = 190) String email,
            @NotBlank String password,
            @NotBlank String confirmPassword,
            @Min(10) @Max(100) Integer age,
            @Size(max = 80) String city,
            @NotNull EducationLevel educationLevel,
            @Size(max = 5) String language,
            /** "TEACHER" creates a teacher account (can make classes); anything else is a normal student account. */
            @Size(max = 10) String accountType) {
    }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {
    }

    public record ForgotPasswordRequest(@NotBlank @Email @Size(max = 190) String email) {
    }

    public record ResetPasswordRequest(@NotBlank @Size(max = 100) String token, @NotBlank String password,
                                       @NotBlank String confirmPassword) {
    }

    public record GoogleLoginRequest(@NotBlank @Size(max = 4000) String credential) {
    }

    public record GoogleConfigDto(boolean enabled, String clientId) {
    }

    public record UpdateProfileRequest(
            @NotBlank @Size(max = 60) String firstName,
            @NotBlank @Size(max = 60) String lastName,
            @Min(10) @Max(100) Integer age,
            @Size(max = 80) String city,
            @NotNull EducationLevel educationLevel,
            @Size(max = 5) String language) {
    }

    public record UserDto(Long id, String firstName, String lastName, String email, Integer age, String city,
                          EducationLevel educationLevel, String language, Role role, LocalDateTime createdAt) {
    }

    public record AuthResponse(String token, UserDto user) {
    }
}
