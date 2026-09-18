// mysteryverse-api/src/main/java/com/mysteryverse/repository/GameProgressRepository.java
// REPLACE your existing GameProgressRepository.java with this

package com.mysteryverse.repository;

import com.mysteryverse.model.GameProgress;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GameProgressRepository extends MongoRepository<GameProgress, String> {
    Optional<GameProgress> findByUsername(String username);
    List<GameProgress> findAllByOrderByScoreDesc();
}
