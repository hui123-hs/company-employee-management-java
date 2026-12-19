package com.company.manage.common;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class DateUtil {

    private DateUtil() {
    }

    public static LocalDate parse(String text, String label) {
        String value = TextUtil.nullIfBlank(text);
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new BusinessException(label + "格式不正确，请按 yyyy-MM-dd 填写。");
        }
    }
}
