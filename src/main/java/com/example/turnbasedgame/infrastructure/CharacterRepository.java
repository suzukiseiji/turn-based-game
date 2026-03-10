package com.example.turnbasedgame.infrastructure;

import com.example.turnbasedgame.domain.Character;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CharacterRepository extends MongoRepository<Character, String> {
    Optional<Character> findByName(String name);
}
