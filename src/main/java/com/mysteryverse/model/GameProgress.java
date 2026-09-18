package com.mysteryverse.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Document(collection = "game_progress")
public class GameProgress {
    @Id
    private String id;
    private String userId;
    @Indexed(unique = true)
    private String username;
    private int score = 0;
    private int currentLevel = 1;
    private String levelName;
    private int timeTaken;
    private boolean completed;
    private List<Integer> completedLevels = new ArrayList<>();
    private Date lastPlayed;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(int currentLevel) { this.currentLevel = currentLevel; }
    public String getLevelName() { return levelName; }
    public void setLevelName(String levelName) { this.levelName = levelName; }
    public int getTimeTaken() { return timeTaken; }
    public void setTimeTaken(int timeTaken) { this.timeTaken = timeTaken; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public List<Integer> getCompletedLevels() { return completedLevels; }
    public void setCompletedLevels(List<Integer> completedLevels) { this.completedLevels = completedLevels; }
    public Date getLastPlayed() { return lastPlayed; }
    public void setLastPlayed(Date lastPlayed) { this.lastPlayed = lastPlayed; }
}