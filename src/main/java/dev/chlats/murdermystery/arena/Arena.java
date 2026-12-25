package dev.chlats.murdermystery.arena;

import dev.chlats.murdermystery.MurderMysteryPlugin;
import dev.chlats.murdermystery.game.GameManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;

import java.util.ArrayList;
import java.util.List;

public class Arena {
    private final MurderMysteryPlugin plugin;
    private final GameManager gameManager;
    private String name;
    private Location center;
    private int width;
    private int length;
    private int height;

    public Arena(MurderMysteryPlugin plugin, GameManager gameManager, String name, Location center, int width, int length, int height) {
        this.plugin = plugin;
        this.gameManager = gameManager;
        this.name = name;
        this.center = center;
        this.width = width;
        this.length = length;
        this.height = height;
    }

    public MurderMysteryPlugin getPlugin() {
        return plugin;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public String getName() {
        return name;
    }

    public Location getCenter() {
        return center;
    }

    public int getWidth() {
        return width;
    }

    public int getLength() {
        return length;
    }

    public int getHeight() {
        return height;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCenter(Location center) {
        this.center = center;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public void setHeight(int height) {
        this.height = height;
    }
}
