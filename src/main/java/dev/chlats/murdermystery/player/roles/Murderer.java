package dev.chlats.murdermystery.player.roles;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Collections;
import java.util.UUID;

public class Murderer implements PlayerRole {
    @Override
    public void showRole(Player player) {
        player.showTitle(Title.title(
                Component.text("ROLE: MURDERER!").color(NamedTextColor.RED),
                Component.text("Kill everyone to win!").color(NamedTextColor.YELLOW)
        ));
    }

    public static ItemStack getSword() {
        // Create an iron sword
        ItemStack murdererSword = new ItemStack(Material.IRON_SWORD);

        // Edit its meta
        ItemMeta murdererSwordMeta = murdererSword.getItemMeta();
        AttributeModifier modifier = new AttributeModifier(
                UUID.randomUUID(),
                "generic.attack_damage",
                100.0,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlot.HAND
        );
        if (murdererSwordMeta != null) {
            murdererSwordMeta.displayName(Component.text("Murderer's Sword").decoration(TextDecoration.ITALIC, false));
            murdererSwordMeta.setUnbreakable(true);
            murdererSwordMeta.addAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE, modifier);
            murdererSwordMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            murdererSwordMeta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
            murdererSwordMeta.lore(Collections.singletonList(Component
                    .text("A deadly sword for the Murderer.")
                    .decoration(TextDecoration.ITALIC, false)
                    .color(NamedTextColor.GRAY)
            ));
            murdererSword.setItemMeta(murdererSwordMeta);
        }

        return murdererSword;
    }
}
