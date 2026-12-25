package dev.chlats.murdermystery.commands;

import dev.chlats.murdermystery.MurderMysteryPlugin;
import dev.chlats.murdermystery.arena.Arena;
import dev.chlats.murdermystery.arena.ArenaManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class ArenaListCommand implements CommandExecutor {
    private final MurderMysteryPlugin plugin;
    private final ArenaManager arenaManager;

    public ArenaListCommand(MurderMysteryPlugin plugin, ArenaManager arenaManager) {
        this.plugin = plugin;
        this.arenaManager = arenaManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!command.getName().equalsIgnoreCase("murdermystery")) return false;
        if (args.length != 2) {
            commandSender.sendMessage(Component.text("Invalid number of arguments! Try /mm help."));
            return true;
        }
        if (!args[0].equalsIgnoreCase("arena")) return false;
        if (!args[1].equalsIgnoreCase("list")) return false;

        commandSender.sendMessage(Component.text("Arenas:").color(NamedTextColor.GOLD));
        for (Arena arena : arenaManager.getArenas())
            commandSender.sendMessage(Component.text("- " + arena.getName()).color(NamedTextColor.YELLOW));
        return true;
    }
}
