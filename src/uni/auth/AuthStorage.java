package uni.auth;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;

public class AuthStorage {
    private static final File FILE = new File("auth.enc");
    private static final File KEY_FILE = new File("key.env");
    private final Properties props = new Properties();

    private static SecretKey SECRET_KEY;
    private static final int GCM_TAG_LENGTH = 128;
    private static final int IV_LENGTH = 12;

    static {
        try {
            SECRET_KEY = loadKeyFromFile(KEY_FILE);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load AES key from file", e);
        }
    }

    private static SecretKey loadKeyFromFile(File file) throws IOException {
        if (!file.exists()) {
            byte[] keyBytes = new byte[16]; // 128-bit AES
            new SecureRandom().nextBytes(keyBytes);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                String keyBase64 = Base64.getEncoder().encodeToString(keyBytes);
                fos.write(keyBase64.getBytes(StandardCharsets.UTF_8));
            }
            KEY_FILE.setReadOnly();
            return new SecretKeySpec(keyBytes, "AES");
        } else {
            byte[] keyBytes;
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] keyBase64 = fis.readAllBytes();
                keyBytes = Base64.getDecoder().decode(new String(keyBase64, StandardCharsets.UTF_8));
            }
            KEY_FILE.setReadOnly();
            return new SecretKeySpec(keyBytes, "AES");
        }
    }

    public AuthStorage() {
        try {
            if (FILE.exists()) {
                loadEncrypted();
            } else {
                // create default
                props.setProperty("password.salt", PasswordUtil.generateSaltBase64());
                String hash = PasswordUtil.hashPasswordBase64("Admin1234!", props.getProperty("password.salt"));
                props.setProperty("password.hash", hash);
                props.setProperty("failed.attempts", "0");
                props.setProperty("locked.until", "0");
                props.setProperty("smtp.host", "smtp.gmail.com");
                props.setProperty("smtp.port", "587");
                props.setProperty("smtp.user", "ms.karinatk@gmail.com");
                props.setProperty("smtp.pass", "nzvtzvumnxdjbqrf");
                props.setProperty("notify.to", "tkach.karina1122@vu.cdu.edu.ua");
                saveEncrypted();
            }
        } catch (Exception e) {
            throw new RuntimeException("AuthStorage init error", e);
        }
    }

    public synchronized String getSalt() { return props.getProperty("password.salt"); }
    public synchronized String getHash() { return props.getProperty("password.hash"); }
    public synchronized void setHashAndSalt(String hashBase64, String saltBase64) {
        props.setProperty("password.hash", hashBase64);
        props.setProperty("password.salt", saltBase64);
        saveEncrypted();
    }

    public synchronized int getFailedAttempts() {
        return Integer.parseInt(props.getProperty("failed.attempts", "0"));
    }
    public synchronized void setFailedAttempts(int v) {
        props.setProperty("failed.attempts", Integer.toString(v));
        saveEncrypted();
    }

    public synchronized long getLockedUntil() {
        return Long.parseLong(props.getProperty("locked.until", "0"));
    }
    public synchronized void setLockedUntil(long ts) {
        props.setProperty("locked.until", Long.toString(ts));
        saveEncrypted();
    }

    public synchronized String getSmtpHost() { return props.getProperty("smtp.host",""); }
    public synchronized int getSmtpPort() { return Integer.parseInt(props.getProperty("smtp.port","587")); }
    public synchronized String getSmtpUser() { return props.getProperty("smtp.user",""); }
    public synchronized String getSmtpPass() { return props.getProperty("smtp.pass",""); }
    public synchronized String getNotifyTo() { return props.getProperty("notify.to",""); }

    private synchronized void saveEncrypted() {
        FILE.setWritable(true, true);
        try (FileOutputStream fos = new FileOutputStream(FILE)) {
            byte[] iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, SECRET_KEY, new GCMParameterSpec(GCM_TAG_LENGTH, iv));

            byte[] plainBytes = propsToString(props).getBytes(StandardCharsets.UTF_8);
            byte[] encrypted = cipher.doFinal(plainBytes);

            fos.write(iv);
            fos.write(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save encrypted auth file", e);
        }
        finally {
            FILE.setReadOnly();
        }
    }

    private synchronized void loadEncrypted() {
        try (FileInputStream fis = new FileInputStream(FILE)) {
            byte[] iv = new byte[IV_LENGTH];
            int read = 0;
            while (read < IV_LENGTH) {
                int r = fis.read(iv, read, IV_LENGTH - read);
                if (r == -1) throw new IOException("Unexpected end of file while reading IV");
                read += r;
            }

            byte[] encrypted = fis.readAllBytes();

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, SECRET_KEY, new GCMParameterSpec(GCM_TAG_LENGTH, iv));

            byte[] plainBytes = cipher.doFinal(encrypted);
            String s = new String(plainBytes, StandardCharsets.UTF_8);
            props.load(new StringReader(s));
        } catch (Exception e) {
            throw new RuntimeException("Failed to load encrypted auth file", e);
        }
    }

    private String propsToString(Properties p) throws IOException {
        StringWriter sw = new StringWriter();
        p.store(sw, null);
        return sw.toString();
    }
}
