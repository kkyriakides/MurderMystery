package dev.chlats.murdermystery.player.roles;

import dev.chlats.murdermystery.game.GameManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Collections;

public class Medic extends Innocent {
    private BukkitRunnable itemCooldown;

    public void showRole(Player player) {
        player.showTitle(Title.title(
                Component.text("ROLE: MEDIC!").color(NamedTextColor.DARK_GREEN),
                Component.text("Resurrect as many innocents as you can!").color(NamedTextColor.YELLOW)
        ));
    }

    public static ItemStack getApple() {
        // Create a golden apple
        ItemStack medicApple = new ItemStack(Material.GOLDEN_APPLE);

        // Edit its meta
        ItemMeta medicAppleMeta = medicApple.getItemMeta();
        if (medicAppleMeta != null) {
            medicAppleMeta.displayName(Component.text("Resurrection Apple").decoration(TextDecoration.ITALIC, false));
            medicAppleMeta.lore(Collections.singletonList(Component
                    .text("Right-click a fallen player to resurrect them.")
                    .decoration(TextDecoration.ITALIC, false)
                    .color(NamedTextColor.GRAY)
            ));
            medicApple.setItemMeta(medicAppleMeta);
        }

        return medicApple;
    }

    public void startTimer(GameManager gameManager, Player medic) {
        itemCooldown = new BukkitRunnable() {
            @Override
            public void run() {
                if (!gameManager.isGameActive()) cancel();

                medic.sendMessage(Component.text("Resurrection Apple restored!").color(NamedTextColor.GREEN));
                medic.getInventory().addItem(Medic.getApple());
            }
        };

        itemCooldown.runTaskLater(gameManager.getPlugin(), 600); // 30 seconds cooldown
    }

    public BukkitRunnable getItemCooldown() {
        return itemCooldown;
    }
}
