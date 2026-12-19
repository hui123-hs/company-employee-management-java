package com.company.manage.common;

import java.io.Serializable;

public class FlashMessage implements Serializable {

    private final String category;
    private final String message;

    public FlashMessage(String category, String message) {
        this.category = category;
        this.message = message;
    }

    public String getCategory() {
        return category;
    }

    public String getMessage() {
        return message;
    }
}
