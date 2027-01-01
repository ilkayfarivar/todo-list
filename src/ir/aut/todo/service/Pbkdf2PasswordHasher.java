package ir.aut.todo.service;

import ir.aut.todo.domain.PasswordHash;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

public class Pbkdf2PasswordHasher implements PasswordHasher {
    private static final int ITERATIONS = 65_536;
    private static final int KEY_BITS = 256;
    private final SecureRandom random = new SecureRandom();

    @Override public PasswordHash hash(String password) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return new PasswordHash(salt, derive(password, salt));
    }

    @Override public boolean matches(String password, PasswordHash expected) {
        return !password.isEmpty()
                && MessageDigest.isEqual(expected.hash(), derive(password, expected.salt()));
    }

    private static byte[] derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }
}
