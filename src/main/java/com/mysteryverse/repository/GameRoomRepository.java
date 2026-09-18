package com.mysteryverse.repository;

import com.mysteryverse.model.GameRoom;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface GameRoomRepository extends MongoRepository<GameRoom, String> {
    Optional<GameRoom> findByRoomCode(String roomCode);
    List<GameRoom> findByPlayer1OrPlayer2(String player1, String player2);
    List<GameRoom> findByStatusOrderByCreatedAtDesc(String status);
}
