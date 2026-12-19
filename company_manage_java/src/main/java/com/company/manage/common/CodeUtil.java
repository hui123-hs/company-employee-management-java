package com.company.manage.common;

public final class CodeUtil {

    private CodeUtil() {
    }

    /**
     * 例如 prefix=D, max=D010, width=3 => D011；空库时返回 D001。
     */
    public static String nextCode(String prefix, String maxCode, int width) {
        int next = 1;
        if (maxCode != null && maxCode.length() > prefix.length()) {
            try {
                next = Integer.parseInt(maxCode.substring(prefix.length())) + 1;
            } catch (NumberFormatException ignored) {
                next = 1;
            }
        }
        return prefix + String.format("%0" + width + "d", next);
    }
}
