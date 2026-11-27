package com.freshmart.util;

import com.freshmart.exception.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Field-level validation shared by the model classes.
 * Every method returns the cleaned (trimmed) value or throws ValidationException.
 */
public final class InputValidator {

    // Sri Lankan NIC: old format 9 digits + V/X, or new format 12 digits.
    private static final Pattern NIC_PATTERN = Pattern.compile("^(\\d{9}[VvXx]|\\d{12})$");
    // Basic email check: something@domain.tld
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    // Phone: digits only, exactly 10 (for example 0771234567).
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");

    private InputValidator() {
        // utility class, no instances
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static String validateNic(String nic) {
        String cleaned = requireText(nic, "NIC").toUpperCase();
        if (!NIC_PATTERN.matcher(cleaned).matches()) {
            throw new ValidationException("NIC must be 9 digits followed by V or X, or 12 digits.");
        }
        return cleaned;
    }

    public static String validateEmail(String email) {
        String cleaned = requireText(email, "Email").toLowerCase();
        if (!EMAIL_PATTERN.matcher(cleaned).matches()) {
            throw new ValidationException("Email format is invalid (example: name@mail.com).");
        }
        return cleaned;
    }

    public static String validatePhone(String phone) {
        String cleaned = requireText(phone, "Contact number");
        if (!PHONE_PATTERN.matcher(cleaned).matches()) {
            throw new ValidationException("Contact number must contain exactly 10 digits only.");
        }
        return cleaned;
    }

    public static BigDecimal requirePositiveAmount(BigDecimal amount, String fieldName) {
        if (amount == null || amount.signum() <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
        return amount;
    }

    public static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }
        return value;
    }

    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
        return value;
    }

    // ---- Parsers for typed console input ----

    public static BigDecimal parseAmount(String text, String fieldName) {
        try {
            return requirePositiveAmount(new BigDecimal(requireText(text, fieldName).replace(",", "")), fieldName);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a number, for example 450 or 450.50.");
        }
    }

    public static int parseWholeNumber(String text, String fieldName) {
        try {
            return Integer.parseInt(requireText(text, fieldName));
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a whole number.");
        }
    }

    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(requireText(text, "Date"));
        } catch (DateTimeParseException e) {
            throw new ValidationException("Date must use the format yyyy-MM-dd, for example 2026-12-05.");
        }
    }
}
