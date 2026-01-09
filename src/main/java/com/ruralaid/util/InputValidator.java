package com.ruralaid.util;

import com.ruralaid.exception.InvalidInputException;

import java.util.Objects;
import java.util.regex.Pattern;

public final class InputValidator {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private InputValidator() {
    }

    public static void requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty");
        }
    }

    public static void requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new InvalidInputException(fieldName + " must be positive");
        }
    }

    public static void requireEmail(String value, String fieldName) {
        requireNonEmpty(value, fieldName);
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new InvalidInputException(fieldName + " is not a valid email");
        }
    }

    public static void requireNonNull(Object value, String fieldName) {
        if (Objects.isNull(value)) {
            throw new InvalidInputException(fieldName + " cannot be null");
        }
    }
}
