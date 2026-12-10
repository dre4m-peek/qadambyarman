package com.qadam.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** All "qadam.*" settings of application.yml in one typed place. */
@ConfigurationProperties("qadam")
public record AppProperties(Jwt jwt, List<String> corsOrigins, boolean trustProxy, Admin admin,
                            String publicUrl, Mail mail, Google google) {

    public record Jwt(String secret, String issuer, long ttlMinutes) {
    }

    /** Optional first administrator, created at startup only when both values are set. */
    public record Admin(String email, String password) {
    }

    /** "from" empty = demo mode: reset links are printed to the server log instead of being e-mailed. */
    public record Mail(String from) {
    }

    /** OAuth client id of "Sign in with Google" (public by design); empty = the button is hidden. */
    public record Google(String clientId) {
    }
}
