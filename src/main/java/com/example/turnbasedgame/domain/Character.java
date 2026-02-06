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
    private double hitChance; // Chance de acertar, de 0.0 a 1.0
    private double criticalChance; // Chance de acerto crítico, de 0.0 a 1.0

    public Character(String name, int maxHp, int attackPower, double hitChance, double criticalChance) {
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp; // Personagem começa com vida cheia
        this.attackPower = attackPower;
        this.hitChance = hitChance;
        this.criticalChance = criticalChance;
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
     * O ataque pode errar (MISS), ser um acerto normal (NORMAL) ou um acerto crítico (CRITICAL).
     * @param target O personagem que será atacado.
     * @return O tipo de ataque que ocorreu (AttackType).
     */
    public AttackType attack(Character target) {
        if (!this.isAlive()) {
            return AttackType.MISS; // Personagens mortos não atacam
        }

        if (Math.random() > this.hitChance) {
            return AttackType.MISS;
        }

        // Se acertou, verifica se foi um crítico
        if (Math.random() < this.criticalChance) {
            int criticalDamage = (int) (this.attackPower * 1.5); // Dano crítico é 50% maior
            target.takeDamage(criticalDamage);
            return AttackType.CRITICAL;
        } else {
            target.takeDamage(this.attackPower);
            return AttackType.NORMAL;
        }
    }
}
