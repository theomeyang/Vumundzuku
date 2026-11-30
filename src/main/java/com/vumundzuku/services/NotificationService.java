/*package com.vumundzuku.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;


    private void sendEmail(String to, String subject, String body) {

        try{
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Sent email to {}", to);
        }catch(Exception ex){
            log.error("Failed to send email to [{}]", to, ex);
        }
    }

    private void sendSms(String to, String body) {
    }

    @Async
    public void sendWelcomNotification(String email, String phoneNumber, String firstName, String lastName){
        String subject = "Welcome to Vumundzuku";
        String body = String.format("Hello, " + firstName + " " + lastName + "!" + "\n\nWelcome to Vumundzuku Portal! Your account has been created!");

        sendEmail(email, subject, body);

        if(StringUtils.hasText(phoneNumber)){
            sendSms(phoneNumber, String.format("Welcome to Vumundzuku, $s!" + firstName + " " + lastName ));
        }

    }

    @Async
    public void sendApplicationStatusUpdate(String email, String phoneNumber, String status, String remarks){

        String subject = "Application Status Update";
        StringBuilder body = new StringBuilder();
        body.append(String.format("Your application(%s) status has changed to: %s\n\n", status));

        if(StringUtils.hasText(remarks)){
            body.append("Admin Remarks: ").append(remarks).append("\n\n");
        }

        body.append("Log into your dashboard to review your application status.");
        sendEmail(email, subject, body.toString());

        if(StringUtils.hasText(phoneNumber)){
            String smsMsg = String.format("Your application status has changed to: %s\n\n", status);
            sendSms(phoneNumber, smsMsg);
        }

    }
}*/
