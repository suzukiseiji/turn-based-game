package com.example.turnbasedgame.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "gameSessions")
public class GameSession {

    @Id
    private String id;

    private Character player;
    private Character enemy;
    private boolean gameOver;
    private List<String> turnLogs;

    public GameSession() {
        this.turnLogs = new ArrayList<>();
    }

    public GameSession(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
        this.gameOver = false;
        this.turnLogs = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Character getPlayer() {
        return player;
    }

    public void setPlayer(Character player) {
        this.player = player;
    }

    public Character getEnemy() {
        return enemy;
    }

    public void setEnemy(Character enemy) {
        this.enemy = enemy;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public List<String> getTurnLogs() {
        return turnLogs;
    }

    public void setTurnLogs(List<String> turnLogs) {
        this.turnLogs = turnLogs;
    }
}
