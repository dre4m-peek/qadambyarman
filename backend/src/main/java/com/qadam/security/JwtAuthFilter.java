package com.qadam.security;

import com.qadam.entity.User;
import com.qadam.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Reads "Authorization: Bearer <token>". If the token is valid AND the user still exists and is enabled,
 * the request is marked as logged in. The role is read from the database (not from the token), so
 * disabling a user or removing the admin role works immediately.
 * A missing or wrong token simply leaves the request anonymous; SecurityConfig decides what anonymous users may do.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwt;
    private final UserRepository users;

    public JwtAuthFilter(JwtService jwt, UserRepository users) {
        this.jwt = jwt;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            jwt.userId(header.substring(7).trim()).flatMap(users::findById).filter(User::isEnabled).ifPresent(u -> {
                AuthPrincipal principal = new AuthPrincipal(u.getId(), u.getEmail(), u.getRole().name());
                SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                        principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()))));
            });
        }
        chain.doFilter(request, response);
    }
}
