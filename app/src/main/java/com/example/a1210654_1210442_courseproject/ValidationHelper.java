package com.example.a1210654_1210442_courseproject;

import android.util.Patterns;
import java.util.regex.Pattern;

public class ValidationHelper {

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidName(String name) {
        return name != null && name.length() >= 3 && name.length() <= 10;
    }

    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 6 || password.length() > 12) {
            return false;
        }
        Pattern pattern = Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{6,12}$");
        return pattern.matcher(password).matches();
    }

    public static boolean passwordsMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }
}

