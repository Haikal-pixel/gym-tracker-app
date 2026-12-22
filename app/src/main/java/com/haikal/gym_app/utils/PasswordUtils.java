package com.haikal.gym_app.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Hash password (SHA-256 + salt acak). Password lama yang masih plain text tetap bisa
 * dipakai login, lalu otomatis di-upgrade ke hash saat berhasil masuk.
 */
public final class PasswordUtils {

    private static final String PREFIX = "s1$";

    private PasswordUtils() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return PREFIX + toHex(salt) + "$" + toHex(sha256(salt, password));
    }

    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX);
    }

    public static boolean verify(String password, String stored) {
        if (stored == null || password == null) {
            return false;
        }
        if (!isHashed(stored)) {
            return stored.equals(password); // data lama (plain text)
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 3) {
            return false;
        }
        byte[] salt = fromHex(parts[1]);
        byte[] expected = fromHex(parts[2]);
        return MessageDigest.isEqual(sha256(salt, password), expected);
    }

    private static byte[] sha256(byte[] salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        int len = hex.length() / 2;
        byte[] out = new byte[len];
        for (int i = 0; i < len; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }
}
