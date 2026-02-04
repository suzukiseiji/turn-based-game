package com.example.turnbasedgame.web.dto;

/**
 * DTO (Data Transfer Object) para expor o estado atual do jogo.
 * Usamos um Record do Java, que é uma classe imutável e concisa para guardar dados.
 * É ideal para DTOs, como você havia sugerido.
 *
 * @param playerHp HP atual do jogador.
 * @param enemyHp HP atual do inimigo.
 * @param message Uma mensagem sobre o estado do jogo (ex: "Game Over").
 */
public record GameStatusDTO(
    int playerHp,
    int enemyHp,
    String message
) {
}
