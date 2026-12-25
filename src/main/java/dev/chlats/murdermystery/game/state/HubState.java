package dev.chlats.murdermystery.game.state;

import dev.chlats.murdermystery.game.GameManager;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

public class HubState implements GameState {
    private final GameManager gameManager;

    public HubState(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public void onEnter() {

    }

    @Override
    public void onExit() {

    }
}
