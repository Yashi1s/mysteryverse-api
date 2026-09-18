// mysteryverse-api/src/main/java/com/mysteryverse/controller/GameController.java
// REPLACE your existing GameController.java with this

package com.mysteryverse.controller;

import com.mysteryverse.model.GameProgress;
import com.mysteryverse.repository.GameProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "*")
public class GameController {

    @Autowired
    private GameProgressRepository gameProgressRepository;

    // ── Save score after completing a level ──────────────────────────────────
    @PostMapping("/save-score")
    public ResponseEntity<?> saveScore(@RequestBody Map<String, Object> body) {
        try {
            String username = (String) body.get("username");
            int level       = (int) body.get("level");
            int score       = (int) body.get("score");
            int room        = body.containsKey("room") ? (int) body.get("room") : 1;

            // Find existing progress or create new
            GameProgress progress = gameProgressRepository.findByUsername(username)
                .orElse(new GameProgress());

            progress.setUsername(username);

            // Update highest level
            if (level > progress.getCurrentLevel()) {
                progress.setCurrentLevel(level);
            }

            // Update total score
            progress.setScore(progress.getScore() + score);

            // Track completed levels list
            List<Integer> completed = progress.getCompletedLevels();
            if (completed == null) completed = new ArrayList<>();
            if (!completed.contains(level)) completed.add(level);
            progress.setCompletedLevels(completed);

            progress.setLastPlayed(new Date());

            gameProgressRepository.save(progress);

            return ResponseEntity.ok(Map.of(
                "message", "Score saved!",
                "totalScore", progress.getScore(),
                "highestLevel", progress.getCurrentLevel()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ── Get leaderboard (top 20) ─────────────────────────────────────────────
    @GetMapping("/leaderboard")
    public ResponseEntity<?> getLeaderboard() {
        try {
            List<GameProgress> all = gameProgressRepository.findAll();

            List<Map<String, Object>> leaderboard = all.stream()
                .sorted((a, b) -> Integer.compare(b.getScore(), a.getScore()))
                .limit(20)
                .map(p -> {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("username", p.getUsername());
                    entry.put("score", p.getScore());
                    entry.put("level", p.getCurrentLevel());
                    return entry;
                })
                .collect(Collectors.toList());

            return ResponseEntity.ok(leaderboard);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ── Get a player's progress ──────────────────────────────────────────────
    @GetMapping("/progress/{username}")
    public ResponseEntity<?> getProgress(@PathVariable String username) {
        Optional<GameProgress> progress = gameProgressRepository.findByUsername(username);
        if (progress.isPresent()) {
            return ResponseEntity.ok(progress.get());
        }
        return ResponseEntity.ok(Map.of("username", username, "score", 0, "currentLevel", 1));
    }
}
