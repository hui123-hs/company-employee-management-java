package com.company.manage.common;

import java.sql.SQLException;

/**
 * 将 MySQL 常见约束错误转换为对用户友好的提示。
 */
public final class DbErrorUtil {

    private DbErrorUtil() {
    }

    public static String friendlyMessage(Throwable throwable) {
        int code = findErrorCode(throwable);
        return switch (code) {
            case 1062 -> "唯一性约束冲突：编号、名称、身份证号或用户名已存在，请修改后重试。";
            case 1451 -> "数据仍被其他记录引用，无法删除（外键约束）。";
            case 1452 -> "关联的部门、岗位或员工不存在，请检查后重试。";
            case 3819 -> "数据不符合检查约束，请检查日期范围、状态取值等。";
            default -> "数据库操作失败，请检查输入数据后重试。";
        };
    }

    public static int findErrorCode(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof SQLException sqlException) {
                return sqlException.getErrorCode();
            }
            current = current.getCause();
        }
        return -1;
    }
}
