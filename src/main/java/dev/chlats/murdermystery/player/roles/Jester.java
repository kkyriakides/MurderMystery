package dev.chlats.murdermystery.player.roles;

import dev.chlats.murdermystery.game.GameManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Collections;
import java.util.concurrent.ThreadLocalRandom;

public class Jester implements PlayerRole {
    private boolean killedByMurderer = false;

    public void showRole(Player player) {
        player.showTitle(Title.title(
                Component.text("ROLE: JESTER!").color(NamedTextColor.LIGHT_PURPLE),
                Component.text("Get killed by the Murderer!").color(NamedTextColor.YELLOW)
        ));
    }

    public static ItemStack getCompass() {
        // Create a compass
        ItemStack jesterCompass = new ItemStack(Material.COMPASS);

        // Edit its meta
        ItemMeta compassMeta = jesterCompass.getItemMeta();
        if (compassMeta != null) {
            compassMeta.displayName(Component.text("Murderer Compass").decoration(TextDecoration.ITALIC, false));
            compassMeta.lore(Collections.singletonList(Component
                    .text("Points at the location of the Murderer.")
                    .decoration(TextDecoration.ITALIC, false)
                    .color(NamedTextColor.GRAY)
            ));
            jesterCompass.setItemMeta(compassMeta);
        }

        return jesterCompass;
    }

    // Show the Murderer to the Jester
    public static void startCompassTargeting(GameManager gameManager, Player murderer, Player jester) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!gameManager.isGameActive()) {
                    this.cancel();
                    return;
                }

                Location murdererLocation = murderer.getLocation();
                jester.setCompassTarget(murdererLocation);
            }
        }.runTaskTimer(gameManager.getPlugin(), 0, 20); // Run every second (20 ticks)
    }

    // Define and start the Jester sound scheduler
    public static void startJesterSounds(GameManager gameManager) {
        long delay = ThreadLocalRandom.current().nextLong(20 * 10, 20 * 20 + 1); // [10, 30]
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!gameManager.isGameActive()) { // Check if game state is ending
                    // Cancel the task if the game state is ending
                    this.cancel();
                    return;
                }

                Player jester = gameManager.getPlayerManager().getJester();
                if (jester != null)
                    Jester.playJesterHornSound(jester);

                // Schedule the next sound with a random delay between 5 and 20 seconds
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        startJesterSounds(gameManager);
                    }
                }.runTaskLater(gameManager.getPlugin(), delay);
            }
        }.runTaskLater(gameManager.getPlugin(), delay);
    }

    public static void playJesterHornSound(Player jester) {
        Location jesterLocation = jester.getLocation(); // Assuming jester is an instance of the Jester role
        double maxDistance = 25; // Maximum distance where the sound is still audible

        // Loop through all online players
        for (Player player : Bukkit.getOnlinePlayers()) {
            double distance = player.getLocation().distance(jesterLocation);

            // Check if the player is within the maximum distance
            if (distance <= maxDistance) {
                // Calculate volume based on distance (closer means louder)
                float volume = (float) ((maxDistance - distance) / maxDistance);
                // Play the sound for the nearby player at the location of the jester with adjusted volume
                player.playSound(jesterLocation, "minecraft:custom.jester_horn", SoundCategory.MASTER, volume, 1.0f);
            }
        }
    }

    public void setKilledByMurderer(boolean killedByMurderer) {
        this.killedByMurderer = killedByMurderer;
    }

    public boolean gotKilledByMurderer() {
        return killedByMurderer;
    }
}
