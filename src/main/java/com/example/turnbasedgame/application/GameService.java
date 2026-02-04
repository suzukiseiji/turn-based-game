package com.example.turnbasedgame.application;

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

    /**
     * Inicia um novo jogo, criando (ou recriando) os personagens.
     */
    public void startGame() {
        player = new Character("Hero", 100, 20);
        enemy = new Character("Goblin", 50, 10);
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
        int playerAttackPower = player.getAttackPower();
        player.attack(enemy);
        turnLog.add(String.format("%s ataca %s causando %d de dano.", player.getName(), enemy.getName(), playerAttackPower));
        turnLog.add(String.format("%s agora tem %d de HP.", enemy.getName(), enemy.getCurrentHp()));

        // Inimigo contra-ataca se estiver vivo
        if (enemy.isAlive()) {
            int enemyAttackPower = enemy.getAttackPower();
            enemy.attack(player);
            turnLog.add(String.format("%s contra-ataca %s causando %d de dano.", enemy.getName(), player.getName(), enemyAttackPower));
            turnLog.add(String.format("%s agora tem %d de HP.", player.getName(), player.getCurrentHp()));
        }

        // Verifica o fim do jogo
        boolean gameOver = !player.isAlive() || !enemy.isAlive();
        if (!player.isAlive()) {
            turnLog.add("Você foi derrotado! Game Over.");
        } else if (!enemy.isAlive()) {
            turnLog.add("Você venceu! Parabéns!");
        }

        return new AttackResultDTO(player.getCurrentHp(), enemy.getCurrentHp(), turnLog, gameOver);
    }
}
