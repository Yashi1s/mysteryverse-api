package com.mysteryverse.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;
@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    public void sendWelcomeEmail(String toEmail, String username) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("yashikasoff@gmail.com");
            helper.setTo(toEmail);
            helper.setSubject("Welcome to MysteryVerse!");
            String html = "<div style='font-family:monospace;background:#050510;color:#e2e8f0;padding:40px;border-radius:16px;max-width:600px;margin:0 auto;'>"
                + "<div style='text-align:center;margin-bottom:32px;'>"
                + "<h1 style='color:#a78bfa;letter-spacing:4px;font-size:28px;'>MYSTERYVERSE</h1>"
                + "<p style='color:#64748b;'>AI-Powered Escape Room and Interview Quest</p>"
                + "</div>"
                + "<div style='background:#0f1724;border:1px solid #7c3aed44;border-radius:12px;padding:24px;margin-bottom:24px;'>"
                + "<h2 style='color:#fff;margin-top:0;'>Welcome, <span style='color:#a78bfa;'>" + username + "</span>!</h2>"
                + "<p style='color:#94a3b8;line-height:1.8;'>You have successfully joined MysteryVerse. Here is what awaits you:</p>"
                + "<ul style='color:#94a3b8;line-height:2;'>"
                + "<li>Escape Room - Solve 100 levels across 4 rooms</li>"
                + "<li>Interview Quest - 700+ real questions for 20 companies</li>"
                + "<li>Multiplayer - Race friends in real-time</li>"
                + "<li>Daily Streaks - Build your streak every day</li>"
                + "</ul>"
                + "</div>"
                + "<div style='background:#7c3aed22;border:1px solid #7c3aed;border-radius:12px;padding:20px;text-align:center;'>"
                + "<p style='color:#a78bfa;font-weight:bold;font-size:18px;margin:0;'>Start your journey now!</p>"
                + "<p style='color:#64748b;font-size:13px;margin-top:8px;'>Play daily to maintain your streak</p>"
                + "</div>"
                + "<p style='color:#334155;font-size:12px;text-align:center;margin-top:24px;'>2024 MysteryVerse. All rights reserved.</p>"
                + "</div>";
            helper.setText(html, true);
            mailSender.send(message);
            System.out.println("Welcome email sent to: " + toEmail);
        } catch (Exception e) {
            System.out.println("Email send failed: " + e.getMessage());
        }
    }

    public void sendPasswordResetEmail(String toEmail, String code, String username) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("yashikasoff@gmail.com");
            helper.setTo(toEmail);
            helper.setSubject("MysteryVerse — Your Password Reset Code");
            String html = "<div style='font-family:monospace;background:#050510;color:#e2e8f0;padding:40px;border-radius:16px;max-width:600px;margin:0 auto;'>"
                + "<div style='text-align:center;margin-bottom:32px;'>"
                + "<h1 style='color:#a78bfa;letter-spacing:4px;font-size:28px;'>MYSTERYVERSE</h1>"
                + "<p style='color:#64748b;'>Password Reset Request</p>"
                + "</div>"
                + "<div style='background:#0f1724;border:1px solid #7c3aed44;border-radius:12px;padding:24px;margin-bottom:24px;'>"
                + "<h2 style='color:#fff;margin-top:0;'>Hi, <span style='color:#a78bfa;'>" + username + "</span></h2>"
                + "<p style='color:#94a3b8;line-height:1.8;'>Use the code below to reset your password. This code expires in <strong style='color:#f0f4ff;'>15 minutes</strong>.</p>"
                + "<div style='background:#0a0a0f;border:1px solid #b06eff44;border-radius:12px;padding:28px;text-align:center;margin:24px 0;'>"
                + "<span style='color:#b06eff;font-size:48px;font-weight:900;letter-spacing:14px;'>" + code + "</span>"
                + "</div>"
                + "<p style='color:#64748b;font-size:13px;'>If you did not request a password reset, you can safely ignore this email. Your password will not change.</p>"
                + "</div>"
                + "<p style='color:#334155;font-size:12px;text-align:center;margin-top:24px;'>2024 MysteryVerse. All rights reserved.</p>"
                + "</div>";
            helper.setText(html, true);
            mailSender.send(message);
            System.out.println("Reset email sent to: " + toEmail);
        } catch (Exception e) {
            System.out.println("Reset email send failed: " + e.getMessage());
        }
    }
}
