package dev.chlats.murdermystery.game.state;

import dev.chlats.murdermystery.game.GameManager;

public class StartingState implements GameState {
    private final GameManager gameManager;

    public StartingState(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public void onEnter() {

    }

    @Override
    public void onExit() {

    }
}
