package com.mysteryverse.controller;

import com.mysteryverse.model.User;
import com.mysteryverse.model.PasswordResetToken;
import com.mysteryverse.repository.UserRepository;
import com.mysteryverse.repository.PasswordResetTokenRepository;
import com.mysteryverse.service.EmailService;
import com.mysteryverse.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", allowCredentials = "false")
public class AuthController {

    @Autowired UserRepository userRepo;
    @Autowired JwtUtil jwtUtil;
    @Autowired EmailService emailService;
    @Autowired PasswordResetTokenRepository resetTokenRepo;
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"
    );

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String,String> body) {
        String username = body.get("username");
        String email = body.get("email");
        String password = body.get("password");

        if (username==null||username.isBlank()) return ResponseEntity.badRequest().body(Map.of("error","Username is required"));
        if (email==null||email.isBlank()) return ResponseEntity.badRequest().body(Map.of("error","Email is required"));
        if (password==null||password.length()<4) return ResponseEntity.badRequest().body(Map.of("error","Password must be at least 4 characters"));

        if (!EMAIL_PATTERN.matcher(email).matches())
            return ResponseEntity.badRequest().body(Map.of("error","Please enter a valid email address"));

        String[] validDomains = {"gmail.com","yahoo.com","outlook.com","hotmail.com","icloud.com","protonmail.com","rediffmail.com","ymail.com","live.com","msn.com","zoho.com"};
        String emailDomain = email.substring(email.indexOf("@")+1).toLowerCase();
        boolean validDomain = false;
        for (String d : validDomains) { if (emailDomain.equals(d)) { validDomain=true; break; } }
        if (!validDomain) return ResponseEntity.badRequest().body(Map.of("error","Please use a valid email provider (Gmail, Yahoo, Outlook etc.)"));

        if (userRepo.findByUsername(username).isPresent())
            return ResponseEntity.badRequest().body(Map.of("error","Username already taken"));
        if (userRepo.findByEmail(email).isPresent())
            return ResponseEntity.badRequest().body(Map.of("error","Email already registered"));

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(encoder.encode(password));
        userRepo.save(user);

        new Thread(() -> emailService.sendWelcomeEmail(email, username)).start();

        String token = jwtUtil.generateToken(username);
        return ResponseEntity.ok(Map.of("token",token,"username",username,"message","Account created! Welcome email sent."));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String,String> body) {
        String username = body.get("username");
        String password = body.get("password");

        if (username==null||username.isBlank()) return ResponseEntity.badRequest().body(Map.of("error","Username is required"));
        if (password==null||password.isBlank()) return ResponseEntity.badRequest().body(Map.of("error","Password is required"));

        var userOpt = userRepo.findByUsername(username);
        if (userOpt.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error","Username not found"));
        if (!encoder.matches(password, userOpt.get().getPassword()))
            return ResponseEntity.badRequest().body(Map.of("error","Incorrect password"));

        String token = jwtUtil.generateToken(username);
        return ResponseEntity.ok(Map.of("token",token,"username",username));
    }

    // â”€â”€ FORGOT PASSWORD â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String,String> body) {
        String email = body.get("email");
        if (email==null||email.isBlank())
            return ResponseEntity.badRequest().body(Map.of("error","Email is required"));

        var userOpt = userRepo.findByEmail(email);
        if (userOpt.isEmpty())
            return ResponseEntity.badRequest().body(Map.of("error","No account found with this email"));

        // Delete any existing tokens for this email
        resetTokenRepo.deleteByEmail(email);

        // Generate 6-digit code
        String code = String.format("%06d", new Random().nextInt(999999));

        PasswordResetToken token = new PasswordResetToken();
        token.setEmail(email);
        token.setCode(code);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(15)); // 15 min expiry
        resetTokenRepo.save(token);

        new Thread(() -> emailService.sendPasswordResetEmail(email, code, userOpt.get().getUsername())).start();

        return ResponseEntity.ok(Map.of("message","Reset code sent to your email"));
    }

    // â”€â”€ VERIFY CODE + RESET PASSWORD â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String,String> body) {
        String email = body.get("email");
        String code = body.get("code");
        String newPassword = body.get("newPassword");

        if (email==null||code==null||newPassword==null)
            return ResponseEntity.badRequest().body(Map.of("error","All fields are required"));
        if (newPassword.length()<4)
            return ResponseEntity.badRequest().body(Map.of("error","Password must be at least 4 characters"));

        var tokenOpt = resetTokenRepo.findByEmailAndCodeAndUsedFalse(email, code);
        if (tokenOpt.isEmpty())
            return ResponseEntity.badRequest().body(Map.of("error","Invalid or expired code"));

        PasswordResetToken resetToken = tokenOpt.get();
        if (LocalDateTime.now().isAfter(resetToken.getExpiresAt()))
            return ResponseEntity.badRequest().body(Map.of("error","Code has expired. Please request a new one"));

        // Update password
        var userOpt = userRepo.findByEmail(email);
        if (userOpt.isEmpty())
            return ResponseEntity.badRequest().body(Map.of("error","User not found"));

        User user = userOpt.get();
        user.setPassword(encoder.encode(newPassword));
        userRepo.save(user);

        // Mark token as used
        resetToken.setUsed(true);
        resetTokenRepo.save(resetToken);

        return ResponseEntity.ok(Map.of("message","Password reset successful! Please sign in."));
    }
}


