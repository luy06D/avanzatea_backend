package com.avanza.tea.iam.application;

import com.avanza.tea.iam.domain.model.valueobjets.Password;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;

public final class UserPasswords {
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder(12);

    private UserPasswords() {}

    public static Password encode(String rawPassword) {
        Password password = new Password(rawPassword);
        if (!canVerify(password.password())) {
            throw new IllegalArgumentException("La contraseña no puede superar los 72 bytes en UTF-8");
        }
        return new Password(ENCODER.encode(password.password()));
    }

    public static boolean matches(String rawPassword, String hash) {
        return canVerify(rawPassword) && ENCODER.matches(rawPassword, hash);
    }

    public static boolean canVerify(String rawPassword) {
        return rawPassword != null && rawPassword.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
