package com.qadam.controller;

import com.qadam.dto.AuthDtos.AuthResponse;
import com.qadam.dto.AuthDtos.ForgotPasswordRequest;
import com.qadam.dto.AuthDtos.GoogleConfigDto;
import com.qadam.dto.AuthDtos.GoogleLoginRequest;
import com.qadam.dto.AuthDtos.ResetPasswordRequest;
import com.qadam.service.GoogleAuthService;
import org.springframework.web.bind.annotation.GetMapping;
import com.qadam.dto.AuthDtos.LoginRequest;
import com.qadam.dto.AuthDtos.RegisterRequest;
import com.qadam.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Public endpoints: create an account and log in. Controllers stay thin: the logic is in AuthService. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;
    private final GoogleAuthService google;

    public AuthController(AuthService auth, GoogleAuthService google) {
        this.auth = auth;
        this.google = google;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return auth.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return auth.login(request);
    }

    /** Always 202, whether or not the e-mail is registered. */
    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        auth.forgotPassword(request.email());
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        auth.resetPassword(request);
    }

    /** Tells the web page whether to show the "Sign in with Google" button, and with which client id. */
    @GetMapping("/google/config")
    public GoogleConfigDto googleConfig() {
        return google.config();
    }

    @PostMapping("/google")
    public AuthResponse googleLogin(@Valid @RequestBody GoogleLoginRequest request) {
        return google.login(request.credential());
    }
}
