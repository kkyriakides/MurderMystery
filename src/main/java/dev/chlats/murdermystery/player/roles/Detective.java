package dev.chlats.murdermystery.player.roles;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Collections;

public class Detective extends Innocent {
    public void showRole(Player player) {
        player.showTitle(Title.title(
                Component.text("ROLE: DETECTIVE!").color(NamedTextColor.BLUE),
                Component.text("Find and kill the Murderer.").color(NamedTextColor.YELLOW)
        ));
    }

    public static ItemStack getBow() {
        // Create and enchant a bow with infinity
        ItemStack detectiveBow = new ItemStack(Material.BOW);
        detectiveBow.addEnchantment(Enchantment.ARROW_INFINITE, 1);

        // Edit its meta
        ItemMeta detectiveBowMeta = detectiveBow.getItemMeta();
        if(detectiveBowMeta != null) {
            detectiveBowMeta.displayName(Component.text("Detective's Bow").decoration(TextDecoration.ITALIC, false));
            detectiveBowMeta.setUnbreakable(true);
            detectiveBowMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            detectiveBowMeta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
            detectiveBowMeta.lore(Collections.singletonList(Component
                    .text("A deadly bow for the Detective.")
                    .decoration(TextDecoration.ITALIC, false)
                    .color(NamedTextColor.GRAY)
            ));
            detectiveBow.setItemMeta(detectiveBowMeta);
        }

        return detectiveBow;
    }
}
