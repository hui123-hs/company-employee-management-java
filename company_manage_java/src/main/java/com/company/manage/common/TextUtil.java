package com.company.manage.common;

import java.util.Locale;

public final class TextUtil {

    private TextUtil() {
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static String nullIfBlank(String value) {
        String trimmed = trim(value);
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String upperOrNull(String value) {
        String trimmed = nullIfBlank(value);
        return trimmed == null ? null : trimmed.toUpperCase(Locale.ROOT);
    }

    public static String upper(String value) {
        return trim(value).toUpperCase(Locale.ROOT);
    }
}
