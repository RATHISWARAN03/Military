package com.milassert.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordHashUtil {

    private static final String ALGO = "SHA-256";

    public static String hashPassword(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGO);
            byte[] bytes = md.digest(plain.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hashing error", e);
        }
    }

    public static boolean matches(String plain, String hashed) {
        return hashPassword(plain).equals(hashed);
    }
}
