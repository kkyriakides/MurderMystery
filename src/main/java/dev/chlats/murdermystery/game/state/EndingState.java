package dev.chlats.murdermystery.game.state;

import dev.chlats.murdermystery.game.GameManager;
import dev.chlats.murdermystery.player.roles.Medic;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class EndingState implements GameState, Listener {
    private final GameManager gameManager;

    public EndingState(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public void onEnter() {
        Bukkit.getPluginManager().registerEvents(this, gameManager.getPlugin());

        gameManager.clearDroppedItems();

        if (gameManager.getGameTimer() != null) {
            gameManager.getGameTimer().cancel();
        }

        Player medic = gameManager.getPlayerManager().getMedic();
        Medic medicRole = (Medic) gameManager.getPlayerManager().getRole(medic);
        if (medicRole.getItemCooldown() != null) {
            medicRole.getItemCooldown().cancel();
        }

        // Endgame wait
        new BukkitRunnable() {
            int countdown = 5;

            @Override
            public void run() {
                if (countdown > 0) {
                    countdown--;
                } else {
                    gameManager.setGameState(new HubState(gameManager));
                    cancel();
                }
            }
        }.runTaskTimer(gameManager.getPlugin(), 0, 20); // Run every second (20 ticks)
    }

    @Override
    public void onExit() {
        HandlerList.unregisterAll(this);

        // Teleport players back to the lobby and reset game state
        for (Player player : gameManager.getPlayerManager().getInGamePlayers()) {
            if (gameManager.getPlayerManager().getDeadPlayers().contains(player))
                player.setGameMode(GameMode.ADVENTURE);
            player.teleport(gameManager.getQueueManager().getLobbySpawn());
            player.getInventory().clear();
            gameManager.getNameTagManager().removePlayer(player);
        }

        gameManager.clearGameData();
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        // Check if the entity being damaged is a player
        if (event.getEntity() instanceof Player) {
            // Check if the damager is a player
            if (event.getDamager() instanceof Player) {
                // Cancel the event to prevent PvP
                event.setCancelled(true);
            }
        }
    }
}
