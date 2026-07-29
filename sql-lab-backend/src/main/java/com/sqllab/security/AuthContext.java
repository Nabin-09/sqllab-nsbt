package com.sqllab.security;

import com.sqllab.entity.UserRole;

public class AuthContext {

    private static final ThreadLocal<UserAuthInfo> CURRENT_USER = new ThreadLocal<>();

    public record UserAuthInfo(Long userId, String email, UserRole role) {}

    public static void setCurrentUser(Long userId, String email, UserRole role) {
        CURRENT_USER.set(new UserAuthInfo(userId, email, role));
    }

    public static UserAuthInfo getCurrentUser() {
        return CURRENT_USER.get();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }

    public static void requireInstructor() {
        UserAuthInfo user = getCurrentUser();
        if (user == null || user.role() != UserRole.INSTRUCTOR) {
            throw new SecurityException("Access denied: Instructor role required.");
        }
    }

    public static void requireStudent() {
        UserAuthInfo user = getCurrentUser();
        if (user == null || user.role() != UserRole.STUDENT) {
            throw new SecurityException("Access denied: Student role required.");
        }
    }
}
