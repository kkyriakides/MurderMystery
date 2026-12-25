package dev.chlats.murdermystery.player.roles;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;

public class Innocent implements PlayerRole {
    @Override
    public void showRole(Player player) {
        player.showTitle(Title.title(
                Component.text("ROLE: INNOCENT").color(NamedTextColor.GREEN),
                Component.text("Survive for 5 minutes!").color(NamedTextColor.YELLOW)
        ));
    }
}
