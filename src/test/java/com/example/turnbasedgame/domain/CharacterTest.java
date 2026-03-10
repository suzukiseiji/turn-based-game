package com.example.turnbasedgame.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CharacterTest {

    private Character player;
    private Character enemy;

    @BeforeEach
    void setUp() {
        // name, maxHp, attackPower, hitChance (double), criticalChance (double),
        // maxMana
        player = new Character("Hero", 100, 20, 0.9, 0.1, 50); // 90% hit, 10% critical, 50 mana
        enemy = new Character("Goblin", 50, 10, 0.75, 0.05, 20); // 75% hit, 5% critical, 20 mana
    }

    @Test
    @DisplayName("Should decrease HP when character takes damage")
    void takeDamage_shouldDecreaseHp() {
        player.takeDamage(10);
        assertEquals(90, player.getCurrentHp()); // Corrected to getCurrentHp()
    }

    @Test
    @DisplayName("Should not decrease HP below zero when character takes excessive damage")
    void takeDamage_shouldNotDecreaseHpBelowZero() {
        player.takeDamage(150);
        assertEquals(0, player.getCurrentHp()); // Corrected to getCurrentHp()
    }

    @Test
    @DisplayName("Should return true if character is alive")
    void isAlive_shouldReturnTrueWhenHpGreaterThanZero() {
        assertTrue(player.isAlive());
    }

    @Test
    @DisplayName("Should return false if character is not alive (HP is zero)")
    void isAlive_shouldReturnFalseWhenHpIsZero() {
        player.takeDamage(100);
        assertFalse(player.isAlive());
    }

    @Test
    @DisplayName("Should return CRITICAL or NORMAL for a hit when hit chance is 100%")
    void attack_shouldAlwaysHitWhenHitChanceIs100() {
        // 100% hit chance, 0% critical chance for deterministic hit
        Character alwaysHitPlayer = new Character("Perfect Striker", 100, 20, 1.0, 0.0, 0);
        Character target = new Character("Dummy", 100, 10, 0.0, 0.0, 0); // Target for the attack
        AttackType result = alwaysHitPlayer.attack(target); // Pass target to attack method
        // With 100% hit and 0% critical, it should always be NORMAL
        assertEquals(AttackType.NORMAL, result);
        assertEquals(100 - 20, target.getCurrentHp()); // Verify damage
    }

    @Test
    @DisplayName("Should return MISS for a miss when hit chance is 0%")
    void attack_shouldAlwaysMissWhenHitChanceIs0() {
        // 0% hit chance for deterministic miss
        Character alwaysMissPlayer = new Character("Clumsy Attacker", 100, 20, 0.0, 0.0, 0);
        Character target = new Character("Dummy", 100, 10, 0.0, 0.0, 0); // Target for the attack
        assertEquals(AttackType.MISS, alwaysMissPlayer.attack(target)); // Pass target to attack method
        assertEquals(100, target.getCurrentHp()); // Target HP should not change on a miss
    }

    @Test
    @DisplayName("Should apply normal damage on a NORMAL attack")
    void attack_shouldApplyNormalDamageOnNormalAttack() {
        // Attacker with 100% hit, 0% critical
        Character attacker = new Character("Attacker", 100, 20, 1.0, 0.0, 0);
        Character target = new Character("Target", 100, 0, 0.0, 0.0, 0);
        int initialTargetHp = target.getCurrentHp();
        attacker.attack(target); // This will be a NORMAL attack
        assertEquals(initialTargetHp - attacker.getAttackPower(), target.getCurrentHp());
    }

    @Test
    @DisplayName("Should apply critical damage on a CRITICAL attack")
    void attack_shouldApplyCriticalDamageOnCriticalAttack() {
        // Attacker with 100% hit, 100% critical
        Character attacker = new Character("Critical Attacker", 100, 20, 1.0, 1.0, 0);
        Character target = new Character("Target", 100, 0, 0.0, 0.0, 0);
        int initialTargetHp = target.getCurrentHp();
        attacker.attack(target); // This will be a CRITICAL attack
        int expectedDamage = (int) (attacker.getAttackPower() * 1.5);
        assertEquals(initialTargetHp - expectedDamage, target.getCurrentHp());
    }

    @Test
    @DisplayName("Dead character should not be able to attack")
    void attack_deadCharacterCannotAttack() {
        Character deadCharacter = new Character("Dead", 0, 20, 1.0, 0.0, 0); // Character with 0 HP
        Character target = new Character("Target", 100, 0, 0.0, 0.0, 0);
        assertEquals(AttackType.MISS, deadCharacter.attack(target));
        assertEquals(100, target.getCurrentHp()); // Target HP should not change
    }
}