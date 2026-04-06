package com.example.tradinghelper.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender emailSender;
    @Value("${args.user.email}")
    private String userAddress;
    private int unclosedSends = 0;

    public int getUnclosedSends() {
        return unclosedSends;
    }

    @Async
    public void sendSimpleEmail(String subject, String message) {
        unclosedSends++;
        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setFrom("nikodim.fomitch@yandex.ru");
        simpleMailMessage.setTo(userAddress);
        simpleMailMessage.setSubject(subject);
        simpleMailMessage.setText(message);
        emailSender.send(simpleMailMessage);
        unclosedSends--;
    }
}
