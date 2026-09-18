package com.mysteryverse.controller;

import com.mysteryverse.model.GameRoom;
import com.mysteryverse.repository.GameRoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@CrossOrigin(origins = "*")
public class MultiplayerController {

    @Autowired private GameRoomRepository roomRepo;
    @Autowired private SimpMessagingTemplate messaging;

    // ── Create Room ──────────────────────────────────────────────────────────
    @PostMapping("/api/multiplayer/create")
    public ResponseEntity<?> createRoom(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        int level = body.containsKey("level") ? (int) body.get("level") : 1;

        String code = generateCode();
        GameRoom room = new GameRoom();
        room.setRoomCode(code);
        room.setPlayer1(username);
        room.setLevel(level);
        room.setStatus("waiting");
        roomRepo.save(room);

        return ResponseEntity.ok(Map.of(
            "roomCode", code,
            "message", "Room created! Share this code with your friend.",
            "level", level
        ));
    }

    // ── Join Room ────────────────────────────────────────────────────────────
    @PostMapping("/api/multiplayer/join")
    public ResponseEntity<?> joinRoom(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String code = (String) body.get("roomCode");

        Optional<GameRoom> opt = roomRepo.findByRoomCode(code.toUpperCase());
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "Room not found!"));

        GameRoom room = opt.get();
        if ("finished".equals(room.getStatus())) return ResponseEntity.status(400).body(Map.of("error", "Game already finished!"));
        if (room.getPlayer2() != null && !room.getPlayer2().equals(username))
            return ResponseEntity.status(400).body(Map.of("error", "Room is full!"));

        room.setPlayer2(username);
        room.setStatus("playing");
        roomRepo.save(room);

        // Notify both players via WebSocket
        Map<String, Object> startMsg = new HashMap<>();
        startMsg.put("type", "GAME_START");
        startMsg.put("player1", room.getPlayer1());
        startMsg.put("player2", room.getPlayer2());
        startMsg.put("level", room.getLevel());
        startMsg.put("roomCode", code);
        messaging.convertAndSend("/topic/room/" + code, startMsg);

        return ResponseEntity.ok(Map.of(
            "roomCode", code,
            "player1", room.getPlayer1(),
            "player2", username,
            "level", room.getLevel()
        ));
    }

    // ── Get Room Status ──────────────────────────────────────────────────────
    @GetMapping("/api/multiplayer/room/{code}")
    public ResponseEntity<?> getRoom(@PathVariable String code) {
        Optional<GameRoom> opt = roomRepo.findByRoomCode(code.toUpperCase());
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "Room not found"));
        return ResponseEntity.ok(opt.get());
    }

    // ── Player Escaped (winner) ──────────────────────────────────────────────
    @PostMapping("/api/multiplayer/escaped")
    public ResponseEntity<?> playerEscaped(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String code = (String) body.get("roomCode");
        int score = (int) body.get("score");

        Optional<GameRoom> opt = roomRepo.findByRoomCode(code.toUpperCase());
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "Room not found"));

        GameRoom room = opt.get();
        if ("finished".equals(room.getStatus()))
            return ResponseEntity.ok(Map.of("message", "Game already finished", "winner", room.getWinner()));

        // Set winner
        room.setStatus("finished");
        room.setWinner(username);
        room.setFinishedAt(new Date());
        if (username.equals(room.getPlayer1())) room.setPlayer1Score(score);
        else room.setPlayer2Score(score);
        roomRepo.save(room);

        // Notify both players
        Map<String, Object> winMsg = new HashMap<>();
        winMsg.put("type", "GAME_OVER");
        winMsg.put("winner", username);
        winMsg.put("score", score);
        winMsg.put("roomCode", code);
        messaging.convertAndSend("/topic/room/" + code, winMsg);

        return ResponseEntity.ok(Map.of("winner", username, "message", username + " escaped first!"));
    }

    // ── WebSocket: Player Position Update ────────────────────────────────────
    @MessageMapping("/move/{roomCode}")
    public void playerMove(@DestinationVariable String roomCode, Map<String, Object> moveData) {
        messaging.convertAndSend("/topic/room/" + roomCode, moveData);
    }

    // ── WebSocket: Chat / Events ─────────────────────────────────────────────
    @MessageMapping("/event/{roomCode}")
    public void roomEvent(@DestinationVariable String roomCode, Map<String, Object> event) {
        messaging.convertAndSend("/topic/room/" + roomCode, event);
    }

    private String generateCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        Random r = new Random();
        for (int i = 0; i < 6; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }
}
