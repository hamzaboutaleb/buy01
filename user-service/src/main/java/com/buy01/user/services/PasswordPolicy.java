package com.buy01.user.services;

import java.nio.charset.StandardCharsets;

public final class PasswordPolicy {

    public static final int MAX_UTF8_BYTES = 72;

    private PasswordPolicy() {
    }

    public static boolean exceedsBcryptLimit(String password) {
        return password.length() > MAX_UTF8_BYTES || password.getBytes(StandardCharsets.UTF_8).length > MAX_UTF8_BYTES;
    }
}
