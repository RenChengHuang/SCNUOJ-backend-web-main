package com.gzhuoj.usr.utils;

import common.exception.ClientException;
import java.util.Objects;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

public final class UserPasswords {
    private static final String PREFIX = "{pbkdf2-v1}";
    private static final Pbkdf2PasswordEncoder ENCODER =
            Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    private UserPasswords() {}

    public static boolean isEncoded(String value) {
        return value != null && value.startsWith(PREFIX) && value.length() == PREFIX.length() + 96;
    }

    public static String encode(String password) {
        if (password == null || password.isBlank() || password.length() < 8 || password.length() > 128) {
            throw new ClientException("密码长度应为 8 至 128 个字符");
        }
        return PREFIX + ENCODER.encode(password);
    }

    public static boolean matches(String password, String stored) {
        if (password == null || stored == null) return false;
        return isEncoded(stored) ? ENCODER.matches(password, stored.substring(PREFIX.length()))
                                 : Objects.equals(password, stored);
    }
}
