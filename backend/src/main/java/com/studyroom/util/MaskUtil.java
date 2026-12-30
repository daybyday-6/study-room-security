package com.studyroom.util;

/**
 * 敏感字段脱敏工具
 */
public final class MaskUtil {

    private MaskUtil() {}

    /** 手机号脱敏：138****0001 */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /** 学号脱敏：2026****1001 */
    public static String maskStudentNo(String no) {
        if (no == null || no.length() <= 4) return no;
        int keepHead = Math.min(4, no.length() / 2);
        int keepTail = Math.min(4, no.length() - keepHead);
        return no.substring(0, keepHead) + "****" + no.substring(no.length() - keepTail);
    }

    /** 姓名脱敏：李* */
    public static String maskName(String name) {
        if (name == null || name.isEmpty()) return name;
        if (name.length() == 1) return name;
        return name.charAt(0) + "*".repeat(name.length() - 1);
    }
}
