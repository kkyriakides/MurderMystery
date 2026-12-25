package dev.chlats.murdermystery.game;

import dev.chlats.murdermystery.MurderMysteryPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class QueueManager {
    private MurderMysteryPlugin plugin;
    private Location lobbySpawn;
    private final List<Player> queue = new ArrayList<>();

    public QueueManager(MurderMysteryPlugin plugin, Location lobbySpawn) {
        this.plugin = plugin;
        this.lobbySpawn = lobbySpawn;
    }

    public void join(Player player) {
        if (!queue.contains(player)) {
            if (queue.size() > 16)
                player.sendMessage(Component.text("The queue is full!").color(NamedTextColor.RED));
            else {
                queue.add(player);
                player.teleport(lobbySpawn);
                player.sendMessage(Component.text("You have joined the game queue!").color(NamedTextColor.GREEN));
            }
        } else
            player.sendMessage(Component.text("You are already in the queue!").color(NamedTextColor.RED));
    }

    public void leave(Player player) {
        if (queue.contains(player)) {
            queue.remove(player);
            player.teleport(lobbySpawn); // Change this to the hobby location
            player.sendMessage(Component.text("You have left the game queue!").color(NamedTextColor.GREEN));
        } else {
            player.sendMessage(Component.text("You are not in the queue!").color(NamedTextColor.RED));
        }
    }

    public void clearQueue() {
        queue.clear();
    }

    public boolean isPlayerInQueue(Player player) {
        return queue.contains(player);
    }

    public List<Player> getQueue() {
        return queue;
    }

    public Location getLobbySpawn() {
        return lobbySpawn;
    }

    public void setLobbySpawn(Location lobbySpawn) {
        this.lobbySpawn = lobbySpawn;
    }

}