package com.mpai.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    /**
     * සාර්ථකව ලොග් වූ විට යවන ඊමේල් පණිවිඩය
     */
    @Async // Background එකේ ක්‍රියාත්මක වීමට
    public void sendLoginEmail(String toEmail) {
        System.out.println("Processing login email for: " + toEmail);
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Security Alert: New Login to mpAI Pro");

            Context context = new Context();
            context.setVariable("email", toEmail);

            // resources/templates/login-email.html භාවිතා කරයි
            String htmlContent = templateEngine.process("login-email", context);
            
            helper.setText(htmlContent, true);
            mailSender.send(message);
            System.out.println("Login email sent successfully!");
        } catch (Exception e) {
            System.err.println("Error sending login email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * පද්ධතියෙන් ඉවත් වූ විට (Logout) යවන ආරක්ෂිත ඊමේල් පණිවිඩය
     */
    @Async // Logout එක ඉක්මනින් සිදුවන නිසා මෙය අත්‍යවශ්‍යයි
    public void sendLogoutEmail(String toEmail) {
        System.out.println("Processing logout email for: " + toEmail);
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Security Alert: Successfully Logged Out from mpAI Pro");

            String htmlContent = """
                <div style="font-family: 'Segoe UI', Arial, sans-serif; max-width: 600px; margin: auto; border: 1px solid #eee; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 10px rgba(0,0,0,0.05);">
                    <div style="background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%); padding: 30px; text-align: center;">
                        <h1 style="color: white; margin: 0; font-size: 28px; letter-spacing: 1px;">mpAI Pro</h1>
                    </div>
                    <div style="padding: 40px; text-align: center; background-color: #ffffff;">
                        <div style="font-size: 60px; margin-bottom: 20px;">🔒</div>
                        <h2 style="color: #1f2937; font-size: 22px; margin-bottom: 10px;">Safe Logout Confirmed</h2>
                        <p style="color: #4b5563; line-height: 1.8; font-size: 16px;">
                            Hello, <br>
                            You have successfully and securely logged out of your <b>mpAI Pro</b> account. 
                            We’ve sent this email to ensure it was you.
                        </p>
                        <div style="margin-top: 30px; padding: 20px; background-color: #f8fafc; border-radius: 8px;">
                             <p style="color: #64748b; font-size: 14px; margin: 0;">
                                If this was not you, please reset your password immediately to secure your account.
                             </p>
                        </div>
                    </div>
                    <div style="background: #f1f5f9; padding: 20px; text-align: center; color: #94a3b8; font-size: 12px;">
                        © 2026 mpAI Pro Inc. | Secure AI Solutions<br>
                        This is an automated security notification.
                    </div>
                </div>
                """;

            helper.setText(htmlContent, true);
            mailSender.send(message);
            System.out.println("Logout email sent successfully to: " + toEmail);
        } catch (Exception e) {
            System.err.println("CRITICAL: Error sending logout email: " + e.getMessage());
            e.printStackTrace();
        }
    }
}