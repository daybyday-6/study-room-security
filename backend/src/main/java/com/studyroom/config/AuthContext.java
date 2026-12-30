package com.studyroom.config;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 当前登录用户上下文（基于 ThreadLocal）
 */
public final class AuthContext {

    private AuthContext() {}

    @Data
    @AllArgsConstructor
    public static class LoginUser {
        private Long userId;
        private String username;
        private String roleCode;
    }

    private static final ThreadLocal<LoginUser> CONTEXT = new ThreadLocal<>();

    public static void set(LoginUser user) { CONTEXT.set(user); }
    public static LoginUser get() { return CONTEXT.get(); }
    public static void clear() { CONTEXT.remove(); }

    public static Long getUserId() {
        LoginUser u = get();
        return u == null ? null : u.getUserId();
    }
    public static String getUsername() {
        LoginUser u = get();
        return u == null ? "anonymous" : u.getUsername();
    }
    public static String getRoleCode() {
        LoginUser u = get();
        return u == null ? null : u.getRoleCode();
    }
    public static boolean isAdmin() {
        return "ADMIN".equals(getRoleCode());
    }
}
