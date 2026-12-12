package com.server.security;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Хеширование паролей через BCrypt.
 */
public final class PasswordHasher {
    private static final int COST = 10;

    private PasswordHasher() {}

    public static String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(COST));
    }

    public static boolean isHashed(String stored) {
        return stored != null && stored.matches("^\\$2[aby]?\\$\\d{2}\\$.{53}$");
    }

    /**
     * Проверяет пароль. Для старых записей, где пароль лежит открытым текстом,
     * сравнивает строки напрямую (такие записи перехешируются при входе).
     */
    public static boolean matches(String rawPassword, String stored) {
        if (rawPassword == null || stored == null) {
            return false;
        }
        if (isHashed(stored)) {
            return BCrypt.checkpw(rawPassword, stored);
        }
        return java.security.MessageDigest.isEqual(rawPassword.getBytes(), stored.getBytes());
    }
}
