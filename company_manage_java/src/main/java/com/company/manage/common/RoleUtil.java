package com.company.manage.common;

import java.util.LinkedHashMap;
import java.util.Map;

public final class RoleUtil {

    private static final Map<String, String> LABELS = new LinkedHashMap<>();

    static {
        LABELS.put(WebConstants.ROLE_ADMIN, "管理员");
        LABELS.put(WebConstants.ROLE_HR, "人事专员");
        LABELS.put(WebConstants.ROLE_STAFF, "普通员工");
    }

    private RoleUtil() {
    }

    public static Map<String, String> labels() {
        return LABELS;
    }

    public static String label(String role) {
        return LABELS.getOrDefault(role, role == null ? "" : role);
    }
}
