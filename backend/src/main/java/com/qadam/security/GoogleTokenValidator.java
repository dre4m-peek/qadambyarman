package com.qadam.security;

import java.util.Map;
import java.util.Set;

/**
 * Pure checks (no Spring) of the data Google returns for a sign-in token ("tokeninfo" answer).
 * Google itself checks the signature of the token; we additionally check that the token was made for OUR site
 * (aud), comes from Google (iss), is not expired and that the e-mail address is verified by Google.
 */
public final class GoogleTokenValidator {

    private static final Set<String> ISSUERS = Set.of("accounts.google.com", "https://accounts.google.com");

    private GoogleTokenValidator() {
    }

    public record Profile(String sub, String email, String firstName, String lastName, String locale) {
    }

    /** Returns null when everything is fine, otherwise a short problem code. */
    public static String problem(Map<String, String> claims, String expectedClientId, long nowEpochSeconds) {
        if (expectedClientId == null || expectedClientId.isBlank()) {
            return "NOT_CONFIGURED";
        }
        if (!expectedClientId.equals(claims.get("aud"))) {
            return "WRONG_AUDIENCE";
        }
        if (!ISSUERS.contains(claims.get("iss"))) {
            return "WRONG_ISSUER";
        }
        long exp;
        try {
            exp = Long.parseLong(String.valueOf(claims.get("exp")));
        } catch (NumberFormatException e) {
            return "NO_EXPIRY";
        }
        if (exp <= nowEpochSeconds) {
            return "EXPIRED";
        }
        if (!"true".equalsIgnoreCase(claims.get("email_verified"))) {
            return "EMAIL_NOT_VERIFIED";
        }
        String sub = claims.get("sub");
        String email = claims.get("email");
        if (sub == null || sub.isBlank() || email == null || email.isBlank()) {
            return "MISSING_FIELDS";
        }
        return null;
    }

    /** Name for a new account: given name, else full name, else the part of the e-mail before "@". */
    public static Profile profile(Map<String, String> claims) {
        String email = claims.get("email").trim().toLowerCase();
        String first = firstNonBlank(claims.get("given_name"), claims.get("name"), email.substring(0, Math.max(1, email.indexOf('@'))));
        String last = firstNonBlank(claims.get("family_name"), "-");
        return new Profile(claims.get("sub"), email, cut(first, 60), cut(last, 60), claims.get("locale"));
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return "-";
    }

    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }
}
