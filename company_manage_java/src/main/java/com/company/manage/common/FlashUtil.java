package com.company.manage.common;

import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

/**
 * 基于 Session 的一次性提示消息。
 */
public final class FlashUtil {

    public static final String SESSION_KEY = "FLASH_MESSAGES";

    private FlashUtil() {
    }

    public static void success(HttpSession session, String message) {
        add(session, "success", message);
    }

    public static void error(HttpSession session, String message) {
        add(session, "error", message);
    }

    @SuppressWarnings("unchecked")
    public static void add(HttpSession session, String category, String message) {
        Object existing = session.getAttribute(SESSION_KEY);
        List<FlashMessage> messages;
        if (existing instanceof List) {
            messages = (List<FlashMessage>) existing;
        } else {
            messages = new ArrayList<>();
            session.setAttribute(SESSION_KEY, messages);
        }
        messages.add(new FlashMessage(category, message));
    }

    @SuppressWarnings("unchecked")
    public static List<FlashMessage> popAll(HttpSession session) {
        Object existing = session.getAttribute(SESSION_KEY);
        List<FlashMessage> messages = new ArrayList<>();
        if (existing instanceof List) {
            messages.addAll((List<FlashMessage>) existing);
            session.removeAttribute(SESSION_KEY);
        }
        return messages;
    }
}
