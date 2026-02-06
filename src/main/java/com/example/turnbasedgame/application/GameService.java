package com.example.turnbasedgame.application;

import com.example.turnbasedgame.domain.AttackType;
import com.example.turnbasedgame.domain.Character;
import com.example.turnbasedgame.web.dto.AttackResultDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Esta é a camada de serviço da aplicação. Ela orquestra a lógica de negócio.
 * A anotação @Service marca esta classe como um "Bean" do Spring.
 * Isso significa que o Spring irá criar e gerenciar uma instância (um Singleton) desta classe para nós.
 * Poderemos então injetá-la em outras classes, como o nosso Controller.
 */
@Service
public class GameService {

    private Character player;
    private Character enemy;
    private static final double CRITICAL_MULTIPLIER = 1.5;

    /**
     * Inicia um novo jogo, criando (ou recriando) os personagens.
     */
    public void startGame() {
        // hitChance e criticalChance são representados como decimais (ex: 0.9 para 90%)
        player = new Character("Hero", 100, 20, 0.9, 0.15); // 90% de acerto, 15% de crítico
        enemy = new Character("Goblin", 50, 10, 0.75, 0.10);  // 75% de acerto, 10% de crítico
    }

    /**
     * Retorna o estado atual dos personagens.
     * @return Um array com o jogador e o inimigo.
     */
    public Character[] getGameStatus() {
        if (player == null || enemy == null) {
            return null;
        }
        return new Character[]{player, enemy};
    }

    /**
     * Executa uma rodada de ataque.
     * O jogador ataca o inimigo, e se o inimigo sobreviver, ele contra-ataca.
     * @return Um DTO com o resultado do turno.
     */
    public AttackResultDTO attack() {
        List<String> turnLog = new ArrayList<>();

        if (player == null || enemy == null || !player.isAlive() || !enemy.isAlive()) {
            turnLog.add("O jogo não começou ou já terminou. Inicie um novo jogo.");
            return new AttackResultDTO(
                player != null ? player.getCurrentHp() : 0,
                enemy != null ? enemy.getCurrentHp() : 0,
                turnLog,
                true);
        }

        // Jogador ataca
        handleAttack(player, enemy, turnLog);

        // Inimigo contra-ataca se estiver vivo
        if (enemy.isAlive()) {
            handleAttack(enemy, player, turnLog);
        }

        // Verifica o fim do jogo
        boolean gameOver = !player.isAlive() || !enemy.isAlive();
        if (gameOver) {
            if (!player.isAlive()) {
                turnLog.add("Você foi derrotado! Game Over.");
            } else {
                turnLog.add("Você venceu! Parabéns!");
            }
        }

        return new AttackResultDTO(player.getCurrentHp(), enemy.getCurrentHp(), turnLog, gameOver);
    }

    /**
     * Lida com a lógica de um único ataque, atualizando o log de batalha.
     * @param attacker O personagem que ataca.
     * @param target O personagem que é atacado.
     * @param turnLog A lista de logs do turno.
     */
    private void handleAttack(Character attacker, Character target, List<String> turnLog) {
        AttackType attackType = attacker.attack(target);
        String attackerName = attacker.getName();
        String targetName = target.getName();

        switch (attackType) {
            case CRITICAL:
                int criticalDamage = (int) (attacker.getAttackPower() * CRITICAL_MULTIPLIER);
                turnLog.add(String.format("ACERTO CRÍTICO! %s ataca %s causando %d de dano.", attackerName, targetName, criticalDamage));
                turnLog.add(String.format("%s agora tem %d de HP.", targetName, target.getCurrentHp()));
                break;
            case NORMAL:
                turnLog.add(String.format("%s ataca %s causando %d de dano.", attackerName, targetName, attacker.getAttackPower()));
                turnLog.add(String.format("%s agora tem %d de HP.", targetName, target.getCurrentHp()));
                break;
            case MISS:
                turnLog.add(String.format("%s ataca %s, mas erra!", attackerName, targetName));
                break;
        }
    }
}
