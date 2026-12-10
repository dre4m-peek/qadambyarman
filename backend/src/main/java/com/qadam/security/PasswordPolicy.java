package com.qadam.security;

/** Pure password rules (no Spring): 8-72 characters, at least one lower-case letter, one upper-case letter and one digit. */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 72; // BCrypt only uses the first 72 bytes

    private PasswordPolicy() {
    }

    /** Returns null when the password is fine, otherwise a short problem code. */
    public static String problem(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            return "TOO_SHORT";
        }
        if (password.length() > MAX_LENGTH) {
            return "TOO_LONG";
        }
        boolean lower = false;
        boolean upper = false;
        boolean digit = false;
        for (char c : password.toCharArray()) {
            lower |= Character.isLowerCase(c);
            upper |= Character.isUpperCase(c);
            digit |= Character.isDigit(c);
        }
        return lower && upper && digit ? null : "TOO_WEAK";
    }
}
