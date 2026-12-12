package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @org.springframework.beans.factory.annotation.Value("${spring.mail.username:}")
    private String sender;

    public void sendSimpleEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        if (!sender.isBlank()) message.setFrom(sender);
        mailSender.send(message);
    }

    private static final java.security.SecureRandom RANDOM = new java.security.SecureRandom();

    public String sendVerificationCode() {
        return Integer.toString(100000 + RANDOM.nextInt(900000));
    }
}