package com.univ.gestiondemandes.util;

import java.util.regex.Pattern;

public final class Validators {

    private static final Pattern EMAIL = Pattern.compile(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private Validators() { }

    public static boolean isBlank(String s)    { return s == null || s.trim().isEmpty(); }
    public static boolean isNotBlank(String s) { return !isBlank(s); }

    public static boolean isValidEmail(String s) {
        return s != null && EMAIL.matcher(s.trim()).matches();
    }

    public static boolean hasMinLength(String s, int min) {
        return s != null && s.length() >= min;
    }
}
