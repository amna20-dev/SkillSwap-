package com.example.skillswap.utils;

import android.util.Patterns;

public class ValidationUtils {

    // Check empty fields
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Check valid email
    public static boolean isValidEmail(String email) {
        return email != null &&
                Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    // Check password length
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    // Check matching passwords
    public static boolean passwordsMatch(
            String password,
            String confirmPassword
    ) {
        return password != null &&
                password.equals(confirmPassword);
    }
}
