package uni.auth;

public class LockManager {
    private final AuthStorage storage;
    private final EmailSender emailSender;
    private final int maxAttempts = 3;
    private final long lockMillis = 3 * 60 * 1000L; // 3 minutes

    public LockManager(AuthStorage storage, EmailSender sender) {
        this.storage = storage;
        this.emailSender = sender;
    }

    public synchronized boolean isLocked() {
        long until = storage.getLockedUntil();
        return System.currentTimeMillis() < until;
    }

    public synchronized long getLockedUntil() {
        return storage.getLockedUntil();
    }

    public synchronized void recordFailedAttemptAndMaybeLock() {
        int cur = storage.getFailedAttempts();
        cur++;
        storage.setFailedAttempts(cur);
        if (cur >= maxAttempts) {
            long until = System.currentTimeMillis() + lockMillis;
            storage.setLockedUntil(until);
            storage.setFailedAttempts(0); // reset attempts on lock
            // send email (non-blocking)
            new Thread(emailSender::sendLockNotification).start();
        }
    }

    public synchronized void resetAttempts() {
        storage.setFailedAttempts(0);
    }

    public synchronized void unlockNow() {
        storage.setLockedUntil(0L);
        storage.setFailedAttempts(0);
    }
}
