package com.example.turnbasedgame.application;

import com.example.turnbasedgame.domain.AttackType;
import com.example.turnbasedgame.domain.Character;
import com.example.turnbasedgame.web.dto.AttackResultDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings; // Import MockitoSettings
import org.mockito.quality.Strictness; // Import Strictness

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // Added lenient strictness for the class
class GameServiceTest {

    @InjectMocks
    private GameService gameService;

    // Renamed mocks to match field names in GameService for @InjectMocks to work
    @Mock
    private Character player;
    @Mock
    private Character enemy;

    @BeforeEach
    void setUp() {
        // Reset mocks before each test
        reset(player, enemy);
        // @InjectMocks will now automatically inject 'player' and 'enemy' mocks
        // into gameService's private fields because their names match.
        // No need for ReflectionTestUtils.setField here.
    }

    @Test
    @DisplayName("startGame should initialize player and enemy characters")
    void startGame_shouldInitializeCharacters() {
        // When startGame is called, the mocks should be replaced with new Character instances
        // So we need to test the actual initialization, not the mocks
        GameService realGameService = new GameService();
        realGameService.startGame();

        Character[] status = realGameService.getGameStatus();
        assertNotNull(status);
        assertNotNull(status[0]);
        assertNotNull(status[1]);
        assertEquals("Hero", status[0].getName());
        assertEquals(100, status[0].getCurrentHp());
        assertEquals("Goblin", status[1].getName());
        assertEquals(50, status[1].getCurrentHp());
    }

    @Test
    @DisplayName("getGameStatus should return null if game not started")
    void getGameStatus_shouldReturnNullIfGameNotStarted() {
        GameService realGameService = new GameService(); // Use a real instance to avoid mock setup
        assertNull(realGameService.getGameStatus());
    }

    @Test
    @DisplayName("getGameStatus should return player and enemy if game started")
    void getGameStatus_shouldReturnCharactersIfGameStarted() {
        // Given
        // For this test, we only need to ensure player and enemy are not null
        // and their names are returned. No complex behavior is needed from mocks.
        // Removed unnecessary stubbings for getName() as they are not called by gameService.getGameStatus()
        // when the mocks are directly returned.
        // If the actual GameService.getGameStatus() were to call getName() on the characters,
        // these stubs would be necessary. But it just returns the Character objects.

        // When
        Character[] status = gameService.getGameStatus();

        // Then
        assertNotNull(status);
        assertEquals(player, status[0]);
        assertEquals(enemy, status[1]);
    }

    @Test
    @DisplayName("attack should return game over if game not started")
    void attack_shouldReturnGameOverIfGameNotStarted() {
        // Use a real instance to test the initial state check
        GameService realGameService = new GameService();
        AttackResultDTO result = realGameService.attack();

        assertTrue(result.gameOver());
        assertTrue(result.turnLog().contains("O jogo não começou ou já terminou. Inicie um novo jogo."));
    }

    @Test
    @DisplayName("attack should handle player hit and enemy counter-attack hit")
    void attack_playerHitsEnemyHits() {
        // Given
        when(player.isAlive()).thenReturn(true);
        when(player.getName()).thenReturn("Hero");
        when(player.getAttackPower()).thenReturn(20);
        when(player.attack(enemy)).thenReturn(AttackType.NORMAL);
        when(player.getCurrentHp()).thenReturn(90); // Removed lenient()

        // Corrected: enemy should remain alive for this test scenario
        when(enemy.isAlive()).thenReturn(true);
        when(enemy.getName()).thenReturn("Goblin");
        when(enemy.getAttackPower()).thenReturn(10);
        when(enemy.attack(player)).thenReturn(AttackType.NORMAL);
        when(enemy.getCurrentHp()).thenReturn(30); // Removed lenient()

        // When
        AttackResultDTO result = gameService.attack();

        // Then
        verify(player, times(1)).attack(enemy);
        verify(enemy, times(1)).attack(player);
        assertEquals(90, result.playerHp());
        assertEquals(30, result.enemyHp());
        assertFalse(result.gameOver()); // Now this should pass
        assertTrue(result.turnLog().contains("Hero ataca Goblin causando 20 de dano."));
        assertTrue(result.turnLog().contains("Goblin agora tem 30 de HP."));
        assertTrue(result.turnLog().contains("Goblin ataca Hero causando 10 de dano."));
        assertTrue(result.turnLog().contains("Hero agora tem 90 de HP."));
    }

    @Test
    @DisplayName("attack should handle player critical hit and enemy counter-attack miss")
    void attack_playerCriticalHitsEnemyMisses() {
        // Given
        when(player.isAlive()).thenReturn(true);
        when(player.getName()).thenReturn("Hero");
        when(player.getAttackPower()).thenReturn(20);
        when(player.attack(enemy)).thenReturn(AttackType.CRITICAL);
        when(player.getCurrentHp()).thenReturn(100); // Removed lenient()

        when(enemy.isAlive()).thenReturn(true);
        when(enemy.getName()).thenReturn("Goblin");
        when(enemy.getAttackPower()).thenReturn(10);
        when(enemy.attack(player)).thenReturn(AttackType.MISS);
        when(enemy.getCurrentHp()).thenReturn(20); // Removed lenient()

        // When
        AttackResultDTO result = gameService.attack();

        // Then
        verify(player, times(1)).attack(enemy);
        verify(enemy, times(1)).attack(player);
        assertEquals(100, result.playerHp());
        assertEquals(20, result.enemyHp());
        assertFalse(result.gameOver());
        assertTrue(result.turnLog().contains("ACERTO CRÍTICO! Hero ataca Goblin causando 30 de dano."));
        assertTrue(result.turnLog().contains("Goblin agora tem 20 de HP."));
        assertTrue(result.turnLog().contains("Goblin ataca Hero, mas erra!"));
    }

    @Test
    @DisplayName("attack should handle player miss and enemy counter-attack hit")
    void attack_playerMissesEnemyHits() {
        // Given
        when(player.isAlive()).thenReturn(true);
        when(player.getName()).thenReturn("Hero");
        when(player.getAttackPower()).thenReturn(20);
        when(player.attack(enemy)).thenReturn(AttackType.MISS);
        when(player.getCurrentHp()).thenReturn(90); // Removed lenient()

        when(enemy.isAlive()).thenReturn(true);
        when(enemy.getName()).thenReturn("Goblin");
        when(enemy.getAttackPower()).thenReturn(10);
        when(enemy.attack(player)).thenReturn(AttackType.NORMAL);
        when(enemy.getCurrentHp()).thenReturn(50); // Removed lenient()

        // When
        AttackResultDTO result = gameService.attack();

        // Then
        verify(player, times(1)).attack(enemy);
        verify(enemy, times(1)).attack(player);
        assertEquals(90, result.playerHp());
        assertEquals(50, result.enemyHp());
        assertFalse(result.gameOver());
        assertTrue(result.turnLog().contains("Hero ataca Goblin, mas erra!"));
        assertTrue(result.turnLog().contains("Goblin ataca Hero causando 10 de dano."));
        assertTrue(result.turnLog().contains("Hero agora tem 90 de HP."));
    }

    @Test
    @DisplayName("attack should handle both player and enemy miss")
    void attack_bothMiss() {
        // Given
        when(player.isAlive()).thenReturn(true);
        when(player.getName()).thenReturn("Hero");
        when(player.getAttackPower()).thenReturn(20);
        when(player.attack(enemy)).thenReturn(AttackType.MISS);
        when(player.getCurrentHp()).thenReturn(100); // Removed lenient()

        when(enemy.isAlive()).thenReturn(true);
        when(enemy.getName()).thenReturn("Goblin");
        when(enemy.getAttackPower()).thenReturn(10);
        when(enemy.attack(player)).thenReturn(AttackType.MISS);
        when(enemy.getCurrentHp()).thenReturn(50); // Removed lenient()

        // When
        AttackResultDTO result = gameService.attack();

        // Then
        verify(player, times(1)).attack(enemy);
        verify(enemy, times(1)).attack(player);
        assertEquals(100, result.playerHp());
        assertEquals(50, result.enemyHp());
        assertFalse(result.gameOver());
        assertTrue(result.turnLog().contains("Hero ataca Goblin, mas erra!"));
        assertTrue(result.turnLog().contains("Goblin ataca Hero, mas erra!"));
    }

    @Test
    @DisplayName("attack should set gameOver to true when enemy is defeated")
    void attack_enemyDefeated() {
        // Given
        when(player.isAlive()).thenReturn(true);
        when(player.getName()).thenReturn("Hero");
        when(player.getAttackPower()).thenReturn(20);
        when(player.attack(enemy)).thenReturn(AttackType.NORMAL);
        when(player.getCurrentHp()).thenReturn(100); // Removed lenient()

        when(enemy.isAlive()).thenReturn(true, false); // Alive for player attack, then dead
        when(enemy.getName()).thenReturn("Goblin");
        when(enemy.getCurrentHp()).thenReturn(0); // Removed lenient()

        // When
        AttackResultDTO result = gameService.attack();

        // Then
        verify(player, times(1)).attack(enemy);
        verify(enemy, never()).attack(player); // Enemy should not counter-attack if dead
        assertEquals(100, result.playerHp());
        assertEquals(0, result.enemyHp());
        assertTrue(result.gameOver());
        assertTrue(result.turnLog().contains("Hero ataca Goblin causando 20 de dano."));
        assertTrue(result.turnLog().contains("Goblin agora tem 0 de HP."));
        assertTrue(result.turnLog().contains("Você venceu! Parabéns!"));
    }

    @Test
    @DisplayName("attack should set gameOver to true when player is defeated")
    void attack_playerDefeated() {
        // Given
        when(player.isAlive()).thenReturn(true, false); // Alive for player attack, then dead
        when(player.getName()).thenReturn("Hero");
        when(player.getAttackPower()).thenReturn(20);
        when(player.attack(enemy)).thenReturn(AttackType.MISS); // Player misses to simplify
        when(player.getCurrentHp()).thenReturn(0); // Removed lenient()

        when(enemy.isAlive()).thenReturn(true);
        when(enemy.getName()).thenReturn("Goblin");
        when(enemy.getAttackPower()).thenReturn(100); // Enemy deals lethal damage
        when(enemy.attack(player)).thenReturn(AttackType.NORMAL);
        when(enemy.getCurrentHp()).thenReturn(50); // Removed lenient()

        // When
        AttackResultDTO result = gameService.attack();

        // Then
        verify(player, times(1)).attack(enemy);
        verify(enemy, times(1)).attack(player);
        assertEquals(0, result.playerHp());
        assertEquals(50, result.enemyHp());
        assertTrue(result.gameOver());
        assertTrue(result.turnLog().contains("Hero ataca Goblin, mas erra!"));
        assertTrue(result.turnLog().contains("Goblin ataca Hero causando 100 de dano."));
        assertTrue(result.turnLog().contains("Hero agora tem 0 de HP."));
        assertTrue(result.turnLog().contains("Você foi derrotado! Game Over."));
    }
}
