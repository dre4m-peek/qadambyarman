package com.qadam.service;

import com.qadam.config.AppProperties;
import com.qadam.dto.AuthDtos.AuthResponse;
import com.qadam.dto.AuthDtos.GoogleConfigDto;
import com.qadam.engine.Model.EducationLevel;
import com.qadam.entity.User;
import com.qadam.exception.ApiException;
import com.qadam.repository.UserRepository;
import com.qadam.security.GoogleTokenValidator;
import com.qadam.security.GoogleTokenValidator.Profile;
import com.qadam.security.JwtService;
import com.qadam.security.ResetTokens;
import java.time.Instant;
import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** "Sign in with Google": the browser gets a token from Google, we check it and log the person in (or create the account). */
@Service
public class GoogleAuthService {

    private final AppProperties props;
    private final GoogleTokenClient client;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public GoogleAuthService(AppProperties props, GoogleTokenClient client, UserRepository users,
                             PasswordEncoder encoder, JwtService jwt) {
        this.props = props;
        this.client = client;
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    private String clientId() {
        return props.google() == null ? "" : props.google().clientId();
    }

    public GoogleConfigDto config() {
        String id = clientId();
        boolean enabled = id != null && !id.isBlank();
        return new GoogleConfigDto(enabled, enabled ? id : null);
    }

    @Transactional
    public AuthResponse login(String credential) {
        if (!config().enabled()) {
            throw ApiException.notFound("Google sign-in is not configured");
        }
        Map<String, String> claims = client.fetchClaims(credential);
        if (claims == null || GoogleTokenValidator.problem(claims, clientId(), Instant.now().getEpochSecond()) != null) {
            throw ApiException.unauthorized("INVALID_GOOGLE_TOKEN", "Google sign-in failed");
        }
        Profile p = GoogleTokenValidator.profile(claims);

        User user = users.findByGoogleSub(p.sub()).orElse(null);
        if (user == null) {
            user = users.findByEmailIgnoreCase(p.email()).orElse(null);
            if (user != null) {
                // An account with this e-mail already exists. Google has proved that the person owns the e-mail, but the
                // old password may have been set by somebody else (e-mails are not verified at registration), so it is
                // replaced by a random one. The person can sign in with Google or use "forgot password".
                user.setGoogleSub(p.sub());
                user.setPasswordHash(encoder.encode(ResetTokens.newToken()));
            } else {
                user = new User(p.firstName(), p.lastName(), p.email(), encoder.encode(ResetTokens.newToken()), EducationLevel.SCHOOL);
                user.setLanguage(LangUtil.normalize(p.locale()));
                user.setGoogleSub(p.sub());
                users.save(user);
            }
        }
        if (!user.isEnabled()) {
            throw ApiException.forbidden("ACCOUNT_DISABLED", "This account is disabled");
        }
        return new AuthResponse(jwt.create(user), Mapper.user(user));
    }
}
