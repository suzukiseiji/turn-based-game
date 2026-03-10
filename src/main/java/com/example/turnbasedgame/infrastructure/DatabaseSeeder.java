package com.example.turnbasedgame.infrastructure;

import com.example.turnbasedgame.domain.Character;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final CharacterRepository characterRepository;

    public DatabaseSeeder(CharacterRepository characterRepository) {
        this.characterRepository = characterRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Verifica se a coleção está vazia. Se estiver, cria os templates padrão.
        if (characterRepository.count() == 0) {
            System.out.println("Semeando banco de dados com personagens padrão...");

            Character hero = new Character("Hero", 100, 20, 0.9, 0.15, 50);
            Character goblin = new Character("Goblin", 50, 10, 0.75, 0.10, 20);

            characterRepository.save(hero);
            characterRepository.save(goblin);

            System.out.println("Personagens inseridos no MongoDB com sucesso: Hero, Goblin.");
        } else {
            System.out.println("Banco de dados já contém personagens. Nenhuma semeadura necessária.");
        }
    }
}
