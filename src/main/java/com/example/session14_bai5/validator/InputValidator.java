package com.example.session14_bai5.validator;

import com.example.session14_bai5.exception.InvalidInputException;
import java.math.BigDecimal;

public class InputValidator {
    
    public static void validatePositiveNumber(Long value, String fieldName) {
        if (value == null || value <= 0) {
            throw new InvalidInputException(fieldName + " phải là số dương");
        }
    }

    public static void validatePositiveNumber(Integer value, String fieldName) {
        if (value == null || value <= 0) {
            throw new InvalidInputException(fieldName + " phải là số dương");
        }
    }

    public static void validatePositiveDecimal(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException(fieldName + " phải là số dương");
        }
    }

    public static void validateNonNegativeDecimal(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidInputException(fieldName + " không được âm");
        }
    }

    public static void validateNonEmptyString(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " không được trống");
        }
    }

    public static void validateEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        if (email == null || !email.matches(emailRegex)) {
            throw new InvalidInputException("Email không hợp lệ");
        }
    }

    public static Integer parsePositiveInteger(String input, String fieldName) {
        try {
            Integer value = Integer.parseInt(input.trim());
            validatePositiveNumber(value, fieldName);
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " phải là số nguyên");
        }
    }

    public static Long parsePositiveLong(String input, String fieldName) {
        try {
            Long value = Long.parseLong(input.trim());
            validatePositiveNumber(value, fieldName);
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " phải là số nguyên");
        }
    }

    public static BigDecimal parsePositiveDecimal(String input, String fieldName) {
        try {
            BigDecimal value = new BigDecimal(input.trim());
            validatePositiveDecimal(value, fieldName);
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " phải là số hợp lệ");
        }
    }
}

