package dev.chlats.murdermystery.arena;

import dev.chlats.murdermystery.MurderMysteryPlugin;
import dev.chlats.murdermystery.game.GameManager;
import dev.chlats.murdermystery.game.QueueManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ArenaManager {
    private final MurderMysteryPlugin plugin;
    private final List<Arena> arenas = new ArrayList<>();
    private final File configFile;
    private final YamlConfiguration config;

    public ArenaManager(MurderMysteryPlugin plugin, File configFile) {
        this.plugin = plugin;
        this.configFile = configFile;
        this.config = YamlConfiguration.loadConfiguration(configFile);
        loadArenas();
    }

    public void add(Arena arena) {
        arenas.add(arena);
    }

    public void remove(Arena arena) {
        arenas.remove(arena);
    }

    public List<Arena> getArenas() {
        return arenas;
    }

    public void clearAllQueues() {
        for (Arena arena : arenas)
            arena.getGameManager().getQueueManager().clearQueue();
    }

    public void stopAllRunningGames() {
        for (Arena arena : arenas) {
            GameManager gameManager = arena.getGameManager();
            if (gameManager.isGameActive())
                gameManager.endGame();
        }
    }

    public Arena getArena(String name) {
        for (Arena arena : arenas)
            if (arena.getName().equals(name))
                return arena;
        return null;
    }

    private void saveConfig() {
        try {
            config.save(configFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadArenas() {
        for (String name : config.getKeys(false)) {
            boolean missingValues = false;

            // Read data from file
            Location center = stringToLocation(config.getString(name + ".center"));
            if (center == null) missingValues = true;
            int width = config.getInt(name + ".width");
            int length = config.getInt(name + ".length");
            int height = config.getInt(name + ".height");
            Location lobbySpawn = stringToLocation(config.getString(name + ".lobbySpawn"));
            if (lobbySpawn == null) missingValues = true;
            List<Location> spawnLocations = stringListToLocations(config.getStringList(name + ".spawnLocations"));
            List<Location> goldSpawnLocations = stringListToLocations(config.getStringList(name + ".goldSpawnLocations"));

            // Creating the new arena
            if (missingValues) return;
            ArenaGenerator arenaGenerator = new ArenaGenerator(plugin);
            Arena newArena = arenaGenerator.createArena(name, lobbySpawn, center, width, length, height);
            GameManager gameManager = newArena.getGameManager();
            gameManager.addPlayerSpawns(spawnLocations);
            gameManager.addGoldSpawns(goldSpawnLocations);

            arenas.add(newArena);
        }
    }

    private Location stringToLocation(String string) {
        if (string == null) return null;
        String[] parts = string.split(",");
        return new Location(
                Bukkit.getWorld(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2]),
                Double.parseDouble(parts[3])
        );
    }

    private List<Location> stringListToLocations(List<String> strings) {
        return strings.stream().map(this::stringToLocation).collect(Collectors.toList());
    }
}
