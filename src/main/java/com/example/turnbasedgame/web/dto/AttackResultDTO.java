package com.example.turnbasedgame.web.dto;

import java.util.List;

/**
 * DTO para representar o resultado de uma rodada de ataque.
 *
 * @param playerHp HP do jogador após o turno.
 * @param enemyHp HP do inimigo após o turno.
 * @param turnLog Uma lista de mensagens descrevendo os eventos do turno.
 * @param gameOver Indica se o jogo terminou.
 */
public record AttackResultDTO(
    int playerHp,
    int enemyHp,
    List<String> turnLog,
    boolean gameOver
) {
}
