package com.example.turnbasedgame.application;

import com.example.turnbasedgame.domain.ActionType;
import com.example.turnbasedgame.domain.AttackType;
import com.example.turnbasedgame.domain.Character;
import com.example.turnbasedgame.domain.GameSession;
import com.example.turnbasedgame.infrastructure.CharacterRepository;
import com.example.turnbasedgame.infrastructure.GameSessionRepository;
import com.example.turnbasedgame.web.dto.AttackResultDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GameService {

    private final GameSessionRepository gameSessionRepository;
    private final CharacterRepository characterRepository;
    private String activeGameId;

    private static final double CRITICAL_MULTIPLIER = 1.5;
    private static final int SPECIAL_ATTACK_COST = 20;
    private static final double SPECIAL_ATTACK_MULTIPLIER = 2.5;
    private static final int HEAL_COST = 15;
    private static final int HEAL_AMOUNT = 30;

    public GameService(GameSessionRepository gameSessionRepository, CharacterRepository characterRepository) {
        this.gameSessionRepository = gameSessionRepository;
        this.characterRepository = characterRepository;
    }

    public void startGame() {
        // Busca os templates do banco de dados (inseridos pelo seeder)
        Character heroTemplate = characterRepository.findByName("Hero")
                .orElseThrow(() -> new RuntimeException("Personagem Hero não encontrado no banco de dados."));
        Character goblinTemplate = characterRepository.findByName("Goblin")
                .orElseThrow(() -> new RuntimeException("Personagem Goblin não encontrado no banco de dados."));

        // Cria novos personagens baseados nos templates para não alterar a vida do
        // template original no banco
        Character player = new Character(heroTemplate.getName(), heroTemplate.getMaxHp(), heroTemplate.getAttackPower(),
                heroTemplate.getHitChance(), heroTemplate.getCriticalChance(), heroTemplate.getMaxMana());
        Character enemy = new Character(goblinTemplate.getName(), goblinTemplate.getMaxHp(),
                goblinTemplate.getAttackPower(), goblinTemplate.getHitChance(), goblinTemplate.getCriticalChance(),
                goblinTemplate.getMaxMana());

        GameSession newSession = new GameSession(player, enemy);
        newSession = gameSessionRepository.save(newSession);

        this.activeGameId = newSession.getId();
    }

    public Character[] getGameStatus() {
        if (activeGameId == null) {
            return null;
        }
        GameSession session = gameSessionRepository.findById(activeGameId).orElse(null);
        if (session == null) {
            return null;
        }
        return new Character[] { session.getPlayer(), session.getEnemy() };
    }

    public AttackResultDTO attack(ActionType action) {
        List<String> turnLog = new ArrayList<>();

        if (activeGameId == null) {
            turnLog.add("O jogo não começou ou já terminou. Inicie um novo jogo.");
            return new AttackResultDTO(0, 0, turnLog, true);
        }

        GameSession session = gameSessionRepository.findById(activeGameId).orElse(null);
        if (session == null) {
            turnLog.add("O jogo não foi encontrado no banco de dados. Inicie um novo jogo.");
            return new AttackResultDTO(0, 0, turnLog, true);
        }

        Character player = session.getPlayer();
        Character enemy = session.getEnemy();

        if (!player.isAlive() || !enemy.isAlive()) {
            turnLog.add("O jogo já terminou. Inicie um novo jogo.");
            return new AttackResultDTO(player.getCurrentHp(), enemy.getCurrentHp(), turnLog, true);
        }

        handlePlayerAction(player, enemy, action, turnLog);

        if (enemy.isAlive()) {
            handleEnemyAI(enemy, player, turnLog);
        }

        boolean gameOver = !player.isAlive() || !enemy.isAlive();
        if (gameOver) {
            if (!player.isAlive()) {
                turnLog.add("Você foi derrotado! Game Over.");
            } else {
                turnLog.add("Você venceu! Parabéns!");
            }
            session.setGameOver(true);
        }

        // Adiciona os logs de turno
        session.getTurnLogs().addAll(turnLog);

        // Salva estado de volta no banco
        gameSessionRepository.save(session);

        return new AttackResultDTO(player.getCurrentHp(), enemy.getCurrentHp(), turnLog, gameOver);
    }

    private void handleAttack(Character attacker, Character target, List<String> turnLog) {
        AttackType attackType = attacker.attack(target);
        String attackerName = attacker.getName();
        String targetName = target.getName();

        switch (attackType) {
            case CRITICAL:
                int criticalDamage = (int) (attacker.getAttackPower() * CRITICAL_MULTIPLIER);
                turnLog.add(String.format("ACERTO CRÍTICO! %s ataca %s causando %d de dano.", attackerName, targetName,
                        criticalDamage));
                turnLog.add(String.format("%s agora tem %d de HP.", targetName, target.getCurrentHp()));
                break;
            case NORMAL:
                turnLog.add(String.format("%s ataca %s causando %d de dano.", attackerName, targetName,
                        attacker.getAttackPower()));
                turnLog.add(String.format("%s agora tem %d de HP.", targetName, target.getCurrentHp()));
                break;
            case MISS:
                turnLog.add(String.format("%s ataca %s, mas erra!", attackerName, targetName));
                break;
        }
    }

    private void handlePlayerAction(Character player, Character enemy, ActionType action, List<String> turnLog) {
        switch (action) {
            case ATTACK:
                handleAttack(player, enemy, turnLog);
                break;
            case SPECIAL_ATTACK:
                if (player.useSpecialAttack(enemy, SPECIAL_ATTACK_COST, SPECIAL_ATTACK_MULTIPLIER)) {
                    turnLog.add(String.format("HABILIDADE ESPECIAL! %s usa Golpe Devastador em %s!", player.getName(),
                            enemy.getName()));
                    turnLog.add(String.format("%s agora tem %d de HP e %d de Mana.", enemy.getName(),
                            enemy.getCurrentHp(), player.getCurrentMana()));
                } else {
                    turnLog.add(String.format("%s tentou um ataque especial, mas não tem mana suficiente (%d/%d)!",
                            player.getName(), player.getCurrentMana(), SPECIAL_ATTACK_COST));
                    handleAttack(player, enemy, turnLog);
                }
                break;
            case HEAL:
                if (player.heal(HEAL_COST, HEAL_AMOUNT)) {
                    turnLog.add(String.format("CURA! %s recuperou %d de HP!", player.getName(), HEAL_AMOUNT));
                    turnLog.add(String.format("%s agora tem %d de HP e %d de Mana.", player.getName(),
                            player.getCurrentHp(), player.getCurrentMana()));
                } else {
                    turnLog.add(String.format("%s tentou se curar, mas não tem mana suficiente (%d/%d)!",
                            player.getName(), player.getCurrentMana(), HEAL_COST));
                    handleAttack(player, enemy, turnLog);
                }
                break;
        }
    }

    private void handleEnemyAI(Character enemy, Character player, List<String> turnLog) {
        if (enemy.getCurrentHp() < (enemy.getMaxHp() * 0.3) && enemy.getCurrentMana() >= HEAL_COST) {
            enemy.heal(HEAL_COST, HEAL_AMOUNT);
            turnLog.add(String.format("%s usa uma poção e se cura!", enemy.getName()));
            turnLog.add(String.format("%s agora tem %d de HP.", enemy.getName(), enemy.getCurrentHp()));
        } else {
            handleAttack(enemy, player, turnLog);
        }
    }
}
