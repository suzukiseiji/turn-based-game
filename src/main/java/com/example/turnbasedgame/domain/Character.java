package com.example.turnbasedgame.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * Esta é a nossa entidade de domínio. Representa um personagem no jogo.
 * Note que esta classe é "pura". Ela não conhece Spring, nem web, nem banco de dados.
 * Ela apenas contém o estado (atributos) e o comportamento (métodos) de um personagem.
 *
 * @Getter e @Setter são do Lombok e criam os métodos get/set para nós em tempo de compilação,
 * reduzindo o código boilerplate.
 */
@Getter
@Setter
public class Character {

    private String name;
    private int maxHp;
    private int currentHp;
    private int attackPower;

    public Character(String name, int maxHp, int attackPower) {
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp; // Personagem começa com vida cheia
        this.attackPower = attackPower;
    }

    /**
     * Aplica dano a este personagem.
     * A vida não pode ser menor que zero.
     * @param damage A quantidade de dano a ser recebida.
     */
    public void takeDamage(int damage) {
        this.currentHp -= damage;
        if (this.currentHp < 0) {
            this.currentHp = 0;
        }
    }

    /**
     * Verifica se o personagem ainda está vivo.
     * @return true se a vida atual for maior que zero.
     */
    public boolean isAlive() {
        return this.currentHp > 0;
    }

    /**
     * Realiza um ataque em outro personagem.
     * @param target O personagem que será atacado.
     */
    public void attack(Character target) {
        if (this.isAlive()) {
            target.takeDamage(this.attackPower);
        }
    }
}
