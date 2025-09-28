package com.bellpatra.auth.service;

import com.bellpatra.auth.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Email Service
 * 
 * Handles email sending for authentication purposes
 * Includes email verification and password reset emails
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    /**
     * Sends email verification email
     */
    public void sendEmailVerification(User user, String verificationToken) {
        try {
            log.info("Sending email verification to: {}", user.getEmail());

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(user.getEmail());
            message.setSubject("Verify Your Email Address - Chakra ERP");
            
            String verificationUrl = frontendUrl + "/verify-email?token=" + verificationToken;
            String emailBody = buildEmailVerificationBody(user, verificationUrl);
            message.setText(emailBody);

            mailSender.send(message);
            log.info("Email verification sent successfully to: {}", user.getEmail());

        } catch (Exception e) {
            log.error("Failed to send email verification to: {}", user.getEmail(), e);
            throw new RuntimeException("Failed to send email verification", e);
        }
    }

    /**
     * Sends password reset email
     */
    public void sendPasswordResetEmail(User user, String resetToken) {
        try {
            log.info("Sending password reset email to: {}", user.getEmail());

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(user.getEmail());
            message.setSubject("Reset Your Password - Chakra ERP");
            
            String resetUrl = frontendUrl + "/reset-password?token=" + resetToken;
            String emailBody = buildPasswordResetBody(user, resetUrl);
            message.setText(emailBody);

            mailSender.send(message);
            log.info("Password reset email sent successfully to: {}", user.getEmail());

        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", user.getEmail(), e);
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }

    /**
     * Sends welcome email
     */
    public void sendWelcomeEmail(User user) {
        try {
            log.info("Sending welcome email to: {}", user.getEmail());

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(user.getEmail());
            message.setSubject("Welcome to Chakra ERP!");
            
            String emailBody = buildWelcomeEmailBody(user);
            message.setText(emailBody);

            mailSender.send(message);
            log.info("Welcome email sent successfully to: {}", user.getEmail());

        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", user.getEmail(), e);
            throw new RuntimeException("Failed to send welcome email", e);
        }
    }

    /**
     * Sends account locked email
     */
    public void sendAccountLockedEmail(User user) {
        try {
            log.info("Sending account locked email to: {}", user.getEmail());

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(user.getEmail());
            message.setSubject("Account Locked - Chakra ERP");
            
            String emailBody = buildAccountLockedBody(user);
            message.setText(emailBody);

            mailSender.send(message);
            log.info("Account locked email sent successfully to: {}", user.getEmail());

        } catch (Exception e) {
            log.error("Failed to send account locked email to: {}", user.getEmail(), e);
            throw new RuntimeException("Failed to send account locked email", e);
        }
    }

    /**
     * Sends security alert email
     */
    public void sendSecurityAlertEmail(User user, String alertType, String details) {
        try {
            log.info("Sending security alert email to: {}", user.getEmail());

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(user.getEmail());
            message.setSubject("Security Alert - Chakra ERP");
            
            String emailBody = buildSecurityAlertBody(user, alertType, details);
            message.setText(emailBody);

            mailSender.send(message);
            log.info("Security alert email sent successfully to: {}", user.getEmail());

        } catch (Exception e) {
            log.error("Failed to send security alert email to: {}", user.getEmail(), e);
            throw new RuntimeException("Failed to send security alert email", e);
        }
    }

    // ===========================================
    // Private Helper Methods
    // ===========================================

    private String buildEmailVerificationBody(User user, String verificationUrl) {
        return String.format("""
            Dear %s %s,
            
            Welcome to Chakra ERP! Please verify your email address to complete your registration.
            
            Click the link below to verify your email:
            %s
            
            This link will expire in 24 hours.
            
            If you didn't create an account with us, please ignore this email.
            
            Best regards,
            The Chakra ERP Team
            """, user.getFirstName(), user.getLastName(), verificationUrl);
    }

    private String buildPasswordResetBody(User user, String resetUrl) {
        return String.format("""
            Dear %s %s,
            
            You requested to reset your password for your Chakra ERP account.
            
            Click the link below to reset your password:
            %s
            
            This link will expire in 1 hour.
            
            If you didn't request a password reset, please ignore this email.
            
            Best regards,
            The Chakra ERP Team
            """, user.getFirstName(), user.getLastName(), resetUrl);
    }

    private String buildWelcomeEmailBody(User user) {
        return String.format("""
            Dear %s %s,
            
            Welcome to Chakra ERP! Your account has been successfully created and verified.
            
            You can now access all the features of our platform:
            - User management
            - Role-based access control
            - Security monitoring
            - And much more!
            
            If you have any questions, please don't hesitate to contact our support team.
            
            Best regards,
            The Chakra ERP Team
            """, user.getFirstName(), user.getLastName());
    }

    private String buildAccountLockedBody(User user) {
        return String.format("""
            Dear %s %s,
            
            Your Chakra ERP account has been temporarily locked due to multiple failed login attempts.
            
            This is a security measure to protect your account. Your account will be automatically unlocked after 30 minutes.
            
            If you believe this is an error, please contact our support team immediately.
            
            Best regards,
            The Chakra ERP Team
            """, user.getFirstName(), user.getLastName());
    }

    private String buildSecurityAlertBody(User user, String alertType, String details) {
        return String.format("""
            Dear %s %s,
            
            We detected unusual activity on your Chakra ERP account.
            
            Alert Type: %s
            Details: %s
            
            If this activity was not authorized by you, please:
            1. Change your password immediately
            2. Review your account activity
            3. Contact our support team
            
            Best regards,
            The Chakra ERP Team
            """, user.getFirstName(), user.getLastName(), alertType, details);
    }
}
