package com.hussein.silverstore.utils;

import android.text.TextUtils;
import android.util.Patterns;

public class ValidationUtils {

    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return !TextUtils.isEmpty(password) && password.length() >= 6;
    }

    public static boolean isValidGrams(String input) {
        if (TextUtils.isEmpty(input)) return false;
        try {
            double val = Double.parseDouble(input);
            return val > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static double parseGrams(String input) {
        try {
            return Double.parseDouble(input.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
