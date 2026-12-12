package com.server.security;

import com.server.model.entities.User;

/**
 * Названия ролей, которые сервер создаёт при старте.
 */
public final class Roles {
    public static final String ADMIN = "Admin";
    public static final String USER = "User";

    private Roles() {}

    public static boolean isAdmin(User user) {
        return user != null && user.getRole() != null
                && ADMIN.equalsIgnoreCase(user.getRole().getRole_name());
    }
}
