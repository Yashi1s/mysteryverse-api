package com.mysteryverse.service;

import com.mysteryverse.model.User;
import com.mysteryverse.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;
import java.util.List;

@Service
public class DailyEmailScheduler {

    @Autowired private UserRepository userRepo;
    @Autowired private JavaMailSender mailSender;

    // Runs every day at 8:00 AM IST (2:30 AM UTC)
    @Scheduled(cron = "0 30 2 * * *", zone = "UTC")
    public void sendDailyReminders() {
        List<User> users = userRepo.findAll();
        System.out.println("Sending daily reminders to " + users.size() + " users...");
        for (User user : users) {
            if (user.getEmail() != null && !user.getEmail().isBlank()) {
                new Thread(() -> sendReminderEmail(user.getEmail(), user.getUsername())).start();
            }
        }
    }

    private void sendReminderEmail(String toEmail, String username) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("yashikasoff@gmail.com");
            helper.setTo(toEmail);
            helper.setSubject("🔥 Your MysteryVerse streak is waiting, " + username + "!");

            String html = "<div style='font-family:monospace;background:#050510;color:#e2e8f0;padding:40px;border-radius:16px;max-width:600px;margin:0 auto;'>"

                // Header
                + "<div style='text-align:center;margin-bottom:32px;'>"
                + "<h1 style='color:#a78bfa;letter-spacing:4px;font-size:28px;margin:0;'>MYSTERYVERSE</h1>"
                + "<p style='color:#64748b;margin:8px 0 0;'>Your daily challenge awaits</p>"
                + "</div>"

                // Main message
                + "<div style='background:#0f1724;border:1px solid #7c3aed44;border-radius:12px;padding:28px;margin-bottom:24px;text-align:center;'>"
                + "<div style='font-size:48px;margin-bottom:16px;'>🔥</div>"
                + "<h2 style='color:#fff;margin:0 0 8px;'>Hey " + username + "!</h2>"
                + "<p style='color:#94a3b8;line-height:1.8;margin:0;'>"
                + "Don't break your streak! Your friends are answering questions right now. "
                + "Come back and stay ahead of the leaderboard."
                + "</p>"
                + "</div>"

                // Stats reminder
                + "<div style='display:flex;gap:12px;margin-bottom:24px;'>"
                + "<div style='flex:1;background:#1a0d2e;border:1px solid #7c3aed44;border-radius:12px;padding:16px;text-align:center;'>"
                + "<div style='color:#a78bfa;font-size:24px;font-weight:900;'>🎯</div>"
                + "<div style='color:#fff;font-weight:700;margin-top:8px;'>Interview Quest</div>"
                + "<div style='color:#64748b;font-size:12px;'>Real company questions</div>"
                + "</div>"
                + "<div style='flex:1;background:#001a2e;border:1px solid #00e5ff44;border-radius:12px;padding:16px;text-align:center;'>"
                + "<div style='color:#00e5ff;font-size:24px;font-weight:900;'>🚪</div>"
                + "<div style='color:#fff;font-weight:700;margin-top:8px;'>Escape Room</div>"
                + "<div style='color:#64748b;font-size:12px;'>New levels to conquer</div>"
                + "</div>"
                + "</div>"

                // CTA Button
                + "<div style='text-align:center;margin-bottom:24px;'>"
                + "<a href='exp://192.168.1.2:8082' style='display:inline-block;background:#a78bfa;color:#fff;text-decoration:none;"
                + "padding:16px 40px;border-radius:12px;font-weight:900;font-size:18px;letter-spacing:1px;'>"
                + "Continue Playing →"
                + "</a>"
                + "</div>"

                // Motivation quote
                + "<div style='background:#7c3aed22;border:1px solid #7c3aed;border-radius:12px;padding:20px;text-align:center;margin-bottom:24px;'>"
                + "<p style='color:#a78bfa;font-style:italic;margin:0;font-size:15px;'>"
                + "\"Success is the sum of small efforts repeated day in and day out.\""
                + "</p>"
                + "<p style='color:#64748b;font-size:12px;margin:8px 0 0;'>— Keep going, " + username + "!</p>"
                + "</div>"

                // Footer
                + "<p style='color:#334155;font-size:12px;text-align:center;margin:0;'>"
                + "© 2024 MysteryVerse. You're receiving this because you signed up.<br>"
                + "Play daily to maintain your streak!"
                + "</p>"
                + "</div>";

            helper.setText(html, true);
            mailSender.send(message);
            System.out.println("Daily reminder sent to: " + toEmail);
        } catch (Exception e) {
            System.out.println("Failed to send reminder to " + toEmail + ": " + e.getMessage());
        }
    }
}
