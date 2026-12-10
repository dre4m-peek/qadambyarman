package com.qadam.security;

/** Who is calling: filled by JwtAuthFilter and injected into controllers with @AuthenticationPrincipal. */
public record AuthPrincipal(Long id, String email, String role) {
}
