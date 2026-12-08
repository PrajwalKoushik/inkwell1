package com.tap.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Password hashing with PBKDF2-HMAC-SHA256 from the JDK (no extra library). Format: base64(salt):base64(hash). */
public final class PasswordUtil {
    private static final int ITERATIONS = 65_536;
    private static final SecureRandom RND = new SecureRandom();

    private PasswordUtil() {}

    public static String hash(String password) {
        byte[] salt = new byte[16];
        RND.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(pbkdf2(password, salt));
    }

    public static boolean verify(String password, String stored) {
        try {
            int c = stored.indexOf(':');
            byte[] salt = Base64.getDecoder().decode(stored.substring(0, c));
            byte[] want = Base64.getDecoder().decode(stored.substring(c + 1));
            return MessageDigest.isEqual(pbkdf2(password, salt), want);   // constant-time compare
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(String password, byte[] salt) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256)).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
