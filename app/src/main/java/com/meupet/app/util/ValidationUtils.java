package com.meupet.app.util;
import android.util.Patterns;
public class ValidationUtils {
    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    public static boolean isPasswordValid(String password) {
        return password != null && password.length() >= 6;
    }
    public static boolean doPasswordsMatch(String password, String confirm) {
        return password != null && password.equals(confirm);
    }
    public static boolean isLocationRequiredForLost(String status, String location) {
        if ("LOST".equals(status) || "FOUND".equals(status)) {
            return location != null && !location.trim().isEmpty();
        }
        return true;
    }
}
