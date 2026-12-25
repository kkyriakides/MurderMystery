package dev.chlats.murdermystery.arena;

import dev.chlats.murdermystery.MurderMysteryPlugin;
import dev.chlats.murdermystery.game.GameManager;
import dev.chlats.murdermystery.game.QueueManager;
import dev.chlats.murdermystery.player.PlayerManager;
import org.bukkit.Location;

public class ArenaGenerator {
    private final MurderMysteryPlugin plugin;

    public ArenaGenerator(MurderMysteryPlugin plugin) {
        this.plugin = plugin;
    }

    public Arena createArena(String name, Location lobbySpawn, Location center, int width, int length, int height) {
        QueueManager queueManager = new QueueManager(plugin, lobbySpawn);
        PlayerManager playerManager = new PlayerManager(plugin);
        GameManager gameManager = new GameManager(plugin, queueManager, playerManager);
        return new Arena(plugin, gameManager, name, center, width, length, height);
    }
}
