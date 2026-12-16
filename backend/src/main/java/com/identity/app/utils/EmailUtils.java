package com.identity.app.utils;

import java.util.Locale;

public final class EmailUtils {
    private EmailUtils() { }

    public static String normalize(String email) { return email.strip().toLowerCase(Locale.ROOT); }
}
