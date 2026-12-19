package model;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordHasher {
    private static final String PREFIX = "v1$";
    private static final int ITERATIONS = 120_000;
    private static final int SALT_BYTES = 12;
    private static final int HASH_BYTES = 20;
    private static final int LEGACY_HASH_BYTES = 21;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password, salt);
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(salt)
                + "$" + Base64.getUrlEncoder().withoutPadding().encodeToString(derived);
    }

    public static boolean matches(String candidate, String storedPassword) {
        if (candidate == null || storedPassword == null) return false;
        if (!storedPassword.startsWith(PREFIX)) return storedPassword.equals(candidate);

        String[] parts = storedPassword.split("\\$", -1);
        if (parts.length != 3 || !"v1".equals(parts[0])) return false;
        try {
            byte[] salt = Base64.getUrlDecoder().decode(parts[1]);
            byte[] expected = Base64.getUrlDecoder().decode(parts[2]);
            if (salt.length != SALT_BYTES
                    || (expected.length != HASH_BYTES && expected.length != LEGACY_HASH_BYTES)) {
                return false;
            }
            return MessageDigest.isEqual(expected, derive(candidate, salt, expected.length));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt) {
        return derive(password, salt, HASH_BYTES);
    }

    private static byte[] derive(String password, byte[] salt, int hashBytes) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, hashBytes * 8);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to secure the account password.", exception);
        } finally {
            spec.clearPassword();
        }
    }
}