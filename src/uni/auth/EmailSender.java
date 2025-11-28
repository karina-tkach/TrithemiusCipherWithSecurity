package uni.auth;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Date;
import java.util.Properties;

public class EmailSender {
    private final AuthStorage storage;

    public EmailSender(AuthStorage storage) {
        this.storage = storage;
    }

    public void sendLockNotification() {
        String host = storage.getSmtpHost();
        int port = storage.getSmtpPort();
        String user = storage.getSmtpUser();
        String pass = storage.getSmtpPass();
        String to = storage.getNotifyTo();

        // If SMTP not configured -> log message and return
        if (user == null || user.isBlank() || pass == null || pass.isBlank()) {
            System.out.println("[EmailSender] SMTP credentials missing — skipping real send. Would notify: " + to);
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth","true");
        props.put("mail.smtp.starttls.enable","true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });

        try {
            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(user));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
            msg.setSubject("Security alert: application locked due to failed logins");
            msg.setText("The application has been locked after 3 unsuccessful login attempts.\nTime: " + new Date());
            msg.setSentDate(new Date());
            Transport.send(msg);
            System.out.println("[EmailSender] Notification sent to " + to);
        } catch (Exception e) {
            System.err.println("[EmailSender] Failed to send email: " + e.getMessage());
        }
    }
}
