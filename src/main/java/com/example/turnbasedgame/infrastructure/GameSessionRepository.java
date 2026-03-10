package com.example.turnbasedgame.infrastructure;

import com.example.turnbasedgame.domain.GameSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameSessionRepository extends MongoRepository<GameSession, String> {
}
