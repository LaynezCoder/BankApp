package com.bankapp.dao;

public class AuthSession {

    private static String token;
    private static Long userId;
    private static String username;
    private static String role;

    public static void set(String t, Long id, String u, String r) {
        token = t;
        userId = id;
        username = u;
        role = r;
    }

    public static void clear() {
        token = null;
        userId = null;
        username = null;
        role = null;
    }

    public static boolean isLoggedIn() {
        return token != null && !token.isEmpty();
    }

    public static String getToken() {
        return token;
    }

    public static String getRole() {
        return role;
    }

    public static String getUsername() {
        return username;
    }

    public static Long getUserId() {
        return userId;
    }
}
