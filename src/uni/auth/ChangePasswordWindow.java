package uni.auth;

import javax.swing.*;
import java.awt.*;

public class ChangePasswordWindow extends JDialog {
    private final AuthStorage storage;
    private final LockManager lockManager;

    public ChangePasswordWindow(Window owner, AuthStorage storage, LockManager lockManager) {
        super(owner, "Change password", ModalityType.APPLICATION_MODAL);
        this.storage = storage;
        this.lockManager = lockManager;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(8,8));
        setPreferredSize(new Dimension(450,300));
        JPanel p = new JPanel(new GridLayout(0,1,4,4));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel passw = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.ipady = 8;

        JButton tgl = new JButton("Show");
        JPasswordField oldPf = new JPasswordField(15);
        JPasswordField newPf = new JPasswordField(15);
        JPasswordField newPf2 = new JPasswordField(15);

        tgl.addActionListener(e -> {
            boolean showing = oldPf.getEchoChar() == 0;
            char echo = showing ? '*' : (char) 0;
            oldPf.setEchoChar(echo);
            newPf.setEchoChar(echo);
            newPf2.setEchoChar(echo);
            tgl.setText(showing ? "Show" : "Hide");
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel l1 = new JLabel("Old password:");
        l1.setFont(oldPf.getFont().deriveFont(Font.BOLD, 16F));
        passw.add(l1, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        oldPf.setFont(oldPf.getFont().deriveFont(Font.BOLD, 16F));
        passw.add(oldPf, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel l2 = new JLabel("New password:");
        l2.setFont(newPf.getFont().deriveFont(Font.BOLD, 16F));
        passw.add(l2, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        newPf.setFont(newPf.getFont().deriveFont(Font.BOLD, 16F));
        passw.add(newPf, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        passw.add(tgl, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel l3 = new JLabel("Repeat new password:");
        l3.setFont(newPf2.getFont().deriveFont(Font.BOLD, 16F));
        passw.add(l3, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 1;
        newPf2.setFont(newPf2.getFont().deriveFont(Font.BOLD, 16F));
        passw.add(newPf2, gbc);

        p.add(passw);


        JLabel info = new JLabel(" ");
        p.add(info);

        JButton change = new JButton("Change");
        JButton cancel = new JButton("Cancel");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btns.add(cancel);
        btns.add(change);

        add(p, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        change.addActionListener(e -> {
            String oldPass = new String(oldPf.getPassword());
            String n1 = new String(newPf.getPassword());
            String n2 = new String(newPf2.getPassword());

            if (!PasswordUtil.verify(oldPass, storage.getSalt(), storage.getHash())) {
                info.setText("Old password is incorrect.");
                return;
            }
            if (n1 == null || n1.isBlank()) {
                info.setText("New password can't be empty.");
                return;
            }
            if(n1.length() < 5) {
                info.setText("New password must be at least 5 characters long.");
                return;
            }
            if (!n1.equals(n2)) {
                info.setText("New passwords do not match.");
                return;
            }

            String newSalt = PasswordUtil.generateSaltBase64();
            String newHash = PasswordUtil.hashPasswordBase64(n1, newSalt);
            storage.setHashAndSalt(newHash, newSalt);
            lockManager.resetAttempts();
            JOptionPane.showMessageDialog(this, "Password changed successfully.", "Info", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        cancel.addActionListener(e -> dispose());
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }
}
