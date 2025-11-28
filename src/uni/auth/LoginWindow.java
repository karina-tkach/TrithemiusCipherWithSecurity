package uni.auth;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginWindow extends JFrame {
    private final AuthStorage storage;
    private final LockManager lockManager;
    private final Runnable onSuccess;

    public LoginWindow(AuthStorage storage, LockManager lockManager, Runnable onSuccess) {
        this.storage = storage;
        this.lockManager = lockManager;
        this.onSuccess = onSuccess;
        initUI();
    }

    private void initUI() {
        setTitle("Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8,8));
        JPanel panel = new JPanel(new GridLayout(0,1,4,4));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        panel.setPreferredSize(new Dimension(450,200));

        JLabel lb = new JLabel("Enter password:");
        lb.setFont(lb.getFont().deriveFont(Font.BOLD, 16F));

        JPanel passw = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4); // spacing

        JPasswordField pf = new JPasswordField();
        pf.setFont(pf.getFont().deriveFont(Font.BOLD, 16F));

        JButton tgl = new JButton("Show");
        tgl.addActionListener(new ActionListener() {
            private boolean showing = false;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (showing) {
                    pf.setEchoChar('*'); // hide password
                    tgl.setText("Show");
                } else {
                    pf.setEchoChar((char) 0); // show password
                    tgl.setText("Hide");
                }
                showing = !showing;
            }
        });

        // Password field: 3/4 of the width
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.75; // 75% width
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.ipady = 10; // adds extra vertical space
        passw.add(pf, gbc);

        // Button: 1/4 of the width
        gbc.gridx = 1;
        gbc.weightx = 0.25; // 25% width
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.ipady = 10; // adds extra vertical space
        passw.add(tgl, gbc);

        panel.add(lb);
        panel.add(passw);

        JLabel info = new JLabel(" ");
        panel.add(info);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton loginBtn = new JButton("Login");
        JButton changeBtn = new JButton("Change password");
        btns.add(changeBtn);
        btns.add(loginBtn);

        add(panel, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        // action: login
        loginBtn.addActionListener(e -> {
            if (lockManager.isLocked()) {
                long until = lockManager.getLockedUntil();
                info.setText("Locked until: " + new java.util.Date(until));
                return;
            }
            String pass = new String(pf.getPassword());
            boolean ok = PasswordUtil.verify(pass, storage.getSalt(), storage.getHash());
            if (ok) {
                lockManager.resetAttempts();
                dispose();
                SwingUtilities.invokeLater(onSuccess);
            } else {
                lockManager.recordFailedAttemptAndMaybeLock();
                if (lockManager.isLocked()) {
                    info.setText("Locked for 3 minutes. Notification sent.");
                } else {
                    info.setText("Wrong password. Attempts: " + storage.getFailedAttempts());
                }
            }
        });

        changeBtn.addActionListener(e -> {
            ChangePasswordWindow cpw = new ChangePasswordWindow(this, storage, lockManager);
            cpw.setLocationRelativeTo(this);
            cpw.setVisible(true);
        });

        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }
}
