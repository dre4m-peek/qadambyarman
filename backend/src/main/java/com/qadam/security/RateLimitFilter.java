package com.qadam.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.web.filter.OncePerRequestFilter;

/** Slows down guessing and mail spam, per IP address and minute: 10 logins, 5 registrations, 5 "forgot password" mails, 10 Google sign-ins. */
public class RateLimitFilter extends OncePerRequestFilter {

    private final SlidingWindowRateLimiter login = new SlidingWindowRateLimiter(10, 60_000, System::currentTimeMillis);
    private final SlidingWindowRateLimiter register = new SlidingWindowRateLimiter(5, 60_000, System::currentTimeMillis);
    private final SlidingWindowRateLimiter forgot = new SlidingWindowRateLimiter(5, 60_000, System::currentTimeMillis);
    private final SlidingWindowRateLimiter google = new SlidingWindowRateLimiter(10, 60_000, System::currentTimeMillis);
    private final boolean trustProxy;

    public RateLimitFilter(boolean trustProxy) {
        this.trustProxy = trustProxy;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if ("POST".equals(request.getMethod())) {
            String path = request.getRequestURI();
            SlidingWindowRateLimiter limiter = "/api/auth/login".equals(path) ? login
                    : "/api/auth/register".equals(path) ? register
                    : "/api/auth/forgot-password".equals(path) ? forgot
                    : "/api/auth/google".equals(path) ? google : null;
            if (limiter != null && !limiter.tryAcquire(clientIp(request))) {
                response.setStatus(429);
                response.setHeader("Retry-After", "60");
                response.setContentType("application/json");
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                response.getWriter().write("{\"status\":429,\"code\":\"RATE_LIMITED\",\"message\":\"Too many attempts, try again in a minute\"}");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    /** X-Forwarded-For can be faked by the client, so it is trusted only behind our own reverse proxy. */
    private String clientIp(HttpServletRequest request) {
        if (trustProxy) {
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }
}
