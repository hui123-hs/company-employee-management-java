package com.company.manage.common;

/**
 * 业务校验失败异常，消息直接展示给用户。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
