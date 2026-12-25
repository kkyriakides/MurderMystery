package dev.chlats.murdermystery.game;

import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

public class GameListener implements Listener {

    private final GameManager gameManager;
    private final QueueManager queueManager;

    public GameListener(QueueManager queueManager, GameManager gameManager) {
        this.queueManager = queueManager;
        this.gameManager = gameManager;
    }

    @EventHandler
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) {
        if (gameManager.isGameActive()) {
            event.message(Component.text(""));
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if(gameManager.isGameActive() && queueManager.isPlayerInQueue(event.getPlayer())) {
            queueManager.leave(event.getPlayer());
        }
    }

}

