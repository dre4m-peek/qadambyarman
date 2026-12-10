package com.qadam.service;

import com.qadam.dto.AuthDtos.AuthResponse;
import com.qadam.dto.AuthDtos.LoginRequest;
import com.qadam.dto.AuthDtos.RegisterRequest;
import com.qadam.dto.AuthDtos.ResetPasswordRequest;
import com.qadam.config.AppProperties;
import com.qadam.entity.PasswordResetToken;
import com.qadam.repository.PasswordResetTokenRepository;
import com.qadam.security.ResetTokens;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import com.qadam.entity.Role;
import com.qadam.entity.User;
import com.qadam.exception.ApiException;
import com.qadam.repository.UserRepository;
import com.qadam.security.JwtService;
import com.qadam.security.PasswordPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final PasswordResetTokenRepository resetTokens;
    private final MailService mail;
    private final AppProperties props;
    /** Compared against when the e-mail is unknown, so "wrong e-mail" and "wrong password" take equally long. */
    private final String dummyHash;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt,
                       PasswordResetTokenRepository resetTokens, MailService mail, AppProperties props) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.resetTokens = resetTokens;
        this.mail = mail;
        this.props = props;
        this.dummyHash = encoder.encode("not-a-real-password");
    }

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        String problem = PasswordPolicy.problem(r.password());
        if (problem != null) {
            throw ApiException.invalidField("password", problem,
                    "Password must have 8-72 characters, with upper-case, lower-case letters and a digit");
        }
        if (!r.password().equals(r.confirmPassword())) {
            throw ApiException.invalidField("confirmPassword", "PASSWORDS_DO_NOT_MATCH", "Passwords do not match");
        }
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("EMAIL_TAKEN", "This e-mail is already registered");
        }
        User user = new User(r.firstName().trim(), r.lastName().trim(), email,
                encoder.encode(r.password()), r.educationLevel());
        user.setAge(r.age());
        user.setCity(r.city() == null || r.city().isBlank() ? null : r.city().trim());
        user.setLanguage(LangUtil.normalize(r.language()));
        if ("TEACHER".equalsIgnoreCase(r.accountType())) {
            user.setRole(Role.TEACHER);   // a teacher sees only anonymous class summaries, never personal data
        }
        users.save(user);
        return new AuthResponse(jwt.create(user), Mapper.user(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest r) {
        User user = users.findByEmailIgnoreCase(r.email().trim()).orElse(null);
        boolean ok = encoder.matches(r.password(), user == null ? dummyHash : user.getPasswordHash());
        if (user == null || !ok) {
            // The same answer for an unknown e-mail and a wrong password: attackers learn nothing.
            throw ApiException.unauthorized("INVALID_CREDENTIALS", "Wrong e-mail or password");
        }
        if (!user.isEnabled()) {
            throw ApiException.forbidden("ACCOUNT_DISABLED", "This account is disabled");
        }
        return new AuthResponse(jwt.create(user), Mapper.user(user));
    }

    /**
     * "Forgot password": always finishes silently, so nobody can find out which e-mails are registered.
     * A registered, enabled account gets a one-time link that works for 30 minutes.
     */
    @Transactional
    public void forgotPassword(String rawEmail) {
        User user = users.findByEmailIgnoreCase(rawEmail.trim()).orElse(null);
        if (user == null || !user.isEnabled()) {
            return;
        }
        resetTokens.deleteByUserId(user.getId());   // an older link stops working
        String token = ResetTokens.newToken();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        resetTokens.save(new PasswordResetToken(user, ResetTokens.hash(token), now.plusMinutes(ResetTokens.TTL_MINUTES)));
        String base = props.publicUrl() == null || props.publicUrl().isBlank() ? "http://localhost:5173" : props.publicUrl();
        mail.sendPasswordReset(user.getEmail(), base + "/reset-password?token=" + token, user.getLanguage());
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest r) {
        String problem = PasswordPolicy.problem(r.password());
        if (problem != null) {
            throw ApiException.invalidField("password", problem,
                    "Password must have 8-72 characters, with upper-case, lower-case letters and a digit");
        }
        if (!r.password().equals(r.confirmPassword())) {
            throw ApiException.invalidField("confirmPassword", "PASSWORDS_DO_NOT_MATCH", "Passwords do not match");
        }
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        PasswordResetToken t = resetTokens.findByTokenHash(ResetTokens.hash(r.token().trim())).orElse(null);
        if (t == null || !ResetTokens.isUsable(t.getExpiresAt(), t.getUsedAt(), now)) {
            throw ApiException.conflict("INVALID_RESET_TOKEN", "This link is invalid or has expired");
        }
        t.getUser().setPasswordHash(encoder.encode(r.password()));
        t.markUsed(now);   // the link works only once
    }
}
