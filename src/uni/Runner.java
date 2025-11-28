package uni;

import uni.auth.AuthStorage;
import uni.auth.EmailSender;
import uni.auth.LockManager;
import uni.auth.LoginWindow;

import javax.swing.*;

public class Runner {
    public static void main(String[] args) {
        // Initialize storage, email, lock manager
        AuthStorage storage = new AuthStorage();
        EmailSender sender = new EmailSender(storage);
        LockManager lockManager = new LockManager(storage, sender);

        LoginWindow login = new LoginWindow(storage, lockManager, () -> {
            // on success -> open main GUI
            TrithemiusCipherGUI gui = new TrithemiusCipherGUI();
            gui.setVisible(true);
        });
        login.setVisible(true);
    }
}
