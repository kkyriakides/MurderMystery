package dev.chlats.murdermystery;

import dev.chlats.murdermystery.arena.ArenaManager;
import dev.chlats.murdermystery.commands.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class MurderMysteryPlugin extends JavaPlugin {
    private ArenaManager arenaManager;

    @Override
    public void onEnable() {
        getLogger().info("MurderMystery plugin is being enabled...");

        File configFile = new File(getDataFolder(), "arenas.yml");
        if (!configFile.exists()) {
            configFile.getParentFile().mkdirs();
            saveResource("arenas.yml", false);
        }

        // Initialize manager
        arenaManager = new ArenaManager(this, configFile);

        // Register all commands
        getCommand("murdermystery").setExecutor(new ArenaListCommand(this, arenaManager));
        getCommand("murdermystery").setExecutor(new ArenaJoinCommand(this, arenaManager));
        getCommand("murdermystery").setExecutor(new ArenaLeaveCommand(this, arenaManager));
        getCommand("murdermystery").setExecutor(new ArenaStartCommand(this, arenaManager));
        getCommand("murdermystery").setExecutor(new ArenaCreateCommand(this, arenaManager));

        getLogger().info("MurderMystery plugin has been enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("MurderMystery plugin is being disabled...");

        // Clear player queue
        if (arenaManager != null)
            arenaManager.clearAllQueues();

        // Stop any running game
        if (arenaManager != null)
            arenaManager.stopAllRunningGames();

        getLogger().info("MurderMystery plugin has been disabled.");
    }
}