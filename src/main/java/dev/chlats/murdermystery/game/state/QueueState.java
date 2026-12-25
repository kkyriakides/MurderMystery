package dev.chlats.murdermystery.game.state;

import dev.chlats.murdermystery.game.GameManager;

public class QueueState implements GameState {
    private final GameManager gameManager;

    public QueueState(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public void onEnter() {

    }

    @Override
    public void onExit() {

    }
}
