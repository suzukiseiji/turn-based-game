package com.example.turnbasedgame.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Esta é a nossa entidade de domínio. Representa um personagem no jogo.
 * Note que esta classe é "pura". Ela não conhece Spring, nem web, nem banco de
 * dados.
 * Ela apenas contém o estado (atributos) e o comportamento (métodos) de um
 * personagem.
 *
 * @Getter e @Setter são do Lombok e criam os métodos get/set para nós em tempo
 *         de compilação,
 *         reduzindo o código boilerplate.
 */
@Getter
@Setter
@Document(collection = "characters")
public class Character {

    @Id
    private String id;

    private String name;
    private int maxHp;
    private int currentHp;
    private int attackPower;
    private double hitChance; // Chance de acertar, de 0.0 a 1.0
    private double criticalChance; // Chance de acerto crítico, de 0.0 a 1.0
    private int maxMana;
    private int currentMana;

    public Character(String name, int maxHp, int attackPower, double hitChance, double criticalChance, int maxMana) {
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp; // Personagem começa com vida cheia
        this.attackPower = attackPower;
        this.hitChance = hitChance;
        this.criticalChance = criticalChance;
        this.maxMana = maxMana;
        this.currentMana = maxMana;
    }

    /**
     * Aplica dano a este personagem.
     * A vida não pode ser menor que zero.
     * 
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
     * 
     * @return true se a vida atual for maior que zero.
     */
    public boolean isAlive() {
        return this.currentHp > 0;
    }

    /**
     * Realiza um ataque em outro personagem.
     * O ataque pode errar (MISS), ser um acerto normal (NORMAL) ou um acerto
     * crítico (CRITICAL).
     * 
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

    /**
     * Usa uma habilidade especial de dano.
     * 
     * @param target           O personagem que será atacado.
     * @param manaCost         O custo de mana.
     * @param damageMultiplier O multiplicador de dano.
     * @return true se a habilidade foi usada com sucesso, false se não houver mana.
     */
    public boolean useSpecialAttack(Character target, int manaCost, double damageMultiplier) {
        if (this.currentMana >= manaCost && this.isAlive()) {
            this.currentMana -= manaCost;
            int damage = (int) (this.attackPower * damageMultiplier);
            target.takeDamage(damage);
            return true;
        }
        return false;
    }

    /**
     * Cura o próprio personagem.
     * 
     * @param manaCost   O custo de mana.
     * @param healAmount A quantidade de cura.
     * @return true se a habilidade foi usada com sucesso, false se não houver mana.
     */
    public boolean heal(int manaCost, int healAmount) {
        if (this.currentMana >= manaCost && this.isAlive()) {
            this.currentMana -= manaCost;
            this.currentHp += healAmount;
            if (this.currentHp > this.maxHp) {
                this.currentHp = this.maxHp;
            }
            return true;
        }
        return false;
    }
}
