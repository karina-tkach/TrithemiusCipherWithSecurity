package uni.auth;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {
    private PasswordUtil() {}
    private static final SecureRandom SR = new SecureRandom();
    private static final int SALT_BYTES = 16;
    private static final int ITERATIONS = 100_000;
    private static final int KEY_LEN = 256; // bits

    public static String generateSaltBase64() {
        byte[] salt = new byte[SALT_BYTES];
        SR.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPasswordBase64(String password, String saltBase64) {
        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LEN);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] key = skf.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(key);
        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    public static boolean verify(String password, String saltBase64, String expectedHashBase64) {
        String h = hashPasswordBase64(password, saltBase64);
        return constantTimeEquals(h, expectedHashBase64);
    }

    private static boolean constantTimeEquals(String a, String b) {
        byte[] aa = a.getBytes();
        byte[] bb = b.getBytes();
        if (aa.length != bb.length) return false;
        int res = 0;
        for (int i = 0; i < aa.length; i++) res |= aa[i] ^ bb[i];
        return res == 0;
    }
}

