package com.mysteryverse.service;

import com.mysteryverse.model.GameProgress;
import com.mysteryverse.repository.GameProgressRepository;
import com.mysteryverse.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GameService {
    @Autowired private GameProgressRepository gameProgressRepository;
    @Autowired private UserRepository userRepository;

    public GameProgress saveProgress(String userId, String username, String levelName, int score, int timeTaken) {
        GameProgress gp = new GameProgress();
        gp.setUserId(userId); gp.setUsername(username);
        gp.setLevelName(levelName); gp.setScore(score);
        gp.setTimeTaken(timeTaken); gp.setCompleted(true);
        userRepository.findById(userId).ifPresent(u -> {
            u.setTotalScore(u.getTotalScore() + score);
            u.setGamesPlayed(u.getGamesPlayed() + 1);
            userRepository.save(u);
        });
        return gameProgressRepository.save(gp);
    }

    public List<GameProgress> getLeaderboard() {
        return gameProgressRepository.findAllByOrderByScoreDesc();
    }
}
