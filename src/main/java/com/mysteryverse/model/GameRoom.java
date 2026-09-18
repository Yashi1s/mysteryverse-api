package com.mysteryverse.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.util.*;

@Document(collection = "game_rooms")
public class GameRoom {
    @Id
    private String id;

    @Indexed(unique = true)
    private String roomCode;

    private String player1;
    private String player2;
    private int level = 1;
    private String status = "waiting"; // waiting | playing | finished
    private String winner;
    private int player1Score = 0;
    private int player2Score = 0;
    private Date createdAt = new Date();
    private Date finishedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getRoomCode() { return roomCode; }
    public void setRoomCode(String roomCode) { this.roomCode = roomCode; }
    public String getPlayer1() { return player1; }
    public void setPlayer1(String player1) { this.player1 = player1; }
    public String getPlayer2() { return player2; }
    public void setPlayer2(String player2) { this.player2 = player2; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }
    public int getPlayer1Score() { return player1Score; }
    public void setPlayer1Score(int s) { this.player1Score = s; }
    public int getPlayer2Score() { return player2Score; }
    public void setPlayer2Score(int s) { this.player2Score = s; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date d) { this.createdAt = d; }
    public Date getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Date d) { this.finishedAt = d; }
}
