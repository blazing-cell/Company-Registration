
package com.company.company_management.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;
    @Value("${app.frontend.url}")
    private String frontendUrl;
    
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

@Async
public void sendPasswordSetupInvitation(
        String recipientEmail,
        String userName,
        String rawToken) {

    String setupLink = frontendUrl
            + "/setup-password?token="
            + rawToken;

    SimpleMailMessage message = new SimpleMailMessage();

    message.setFrom(fromAddress);
    message.setTo(recipientEmail);
    message.setSubject(
            "Set Up Your CompanyHub Account Password");

    message.setText(
            "Hello " + userName + ",\n\n"
            + "An administrator has created an account for you "
            + "in CompanyHub.\n\n"
            + "Please use the link below to set your password:\n\n"
            + setupLink + "\n\n"
            + "This invitation expires in 30 minutes "
            + "and can only be used once.\n\n"
            + "If you were not expecting this invitation, "
            + "please contact your administrator.\n\n"
            + "Regards,\n"
            + "CompanyHub Team"
    );

    mailSender.send(message);
}

    @Async
    public void sendWelcomeEmail(String recipientEmail, String userName) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromAddress);
        message.setTo(recipientEmail);
        message.setSubject("Welcome to Company Management System");
        message.setText(
                "Hello " + userName + ",\n\n"
                + "Your account has been created successfully.\n\n"
                + "You can now use the Company Management System.\n\n"
                + "Regards,\n"
                + "Company Management Team"
        );

        mailSender.send(message);
    }

    @Async
    public void sendCompanySavedEmail(
            String recipientEmail,
            String companyName) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromAddress);
        message.setTo(recipientEmail);
        message.setSubject("Company Registration Confirmation");
        message.setText(
                "Hello,\n\n"
                + "The company \"" + companyName
                + "\" has been saved successfully in the "
                + "Company Management System.\n\n"
                + "Regards,\n"
                + "Company Management Team"
        );

        mailSender.send(message);
    }
}
