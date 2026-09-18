package com.mysteryverse.dto;

public class AuthResponse {
    private String id;
    private String username;
    private String email;
    private String role;
    private String token;
    private int totalScore;

    public AuthResponse() {}
    public AuthResponse(String id, String username, String email, String role, String token, int totalScore) {
        this.id = id; this.username = username; this.email = email;
        this.role = role; this.token = token; this.totalScore = totalScore;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public int getTotalScore() { return totalScore; }
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; }
}