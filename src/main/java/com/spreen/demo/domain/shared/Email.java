package com.spreen.demo.domain.shared;

import java.util.regex.Pattern;

/**
 * Email address for notifications.
 */
public record Email(String value) {

    private static final Pattern PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$");

    public Email {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or blank");
        }
        if (!PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Email format is invalid: " + value);
        }
    }

    public static Email of(String value) {
        return new Email(value);
    }
}
