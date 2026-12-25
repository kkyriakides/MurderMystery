package dev.chlats.murdermystery.commands;

import dev.chlats.murdermystery.MurderMysteryPlugin;
import dev.chlats.murdermystery.arena.Arena;
import dev.chlats.murdermystery.arena.ArenaManager;
import dev.chlats.murdermystery.game.GameManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class ArenaLeaveCommand implements CommandExecutor {
    private final MurderMysteryPlugin plugin;
    private final ArenaManager arenaManager;

    public ArenaLeaveCommand(MurderMysteryPlugin plugin, ArenaManager arenaManager) {
        this.plugin = plugin;
        this.arenaManager = arenaManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage(Component.text("Only players can execute this command."));
            return true;
        }

        Player playerSender = (Player) commandSender;
        if (!command.getName().equalsIgnoreCase("murdermystery")) return false;
        if (args.length != 3) {
            playerSender.sendMessage(Component.text("Invalid number of arguments! Try /mm help."));
            return true;
        }
        if (!args[0].equalsIgnoreCase("arena")) return false;
        if (!args[1].equalsIgnoreCase("leave")) return false;

        String name = args[2];
        Arena arenaToJoin = arenaManager.getArena(name);
        if (arenaToJoin == null) {
            playerSender.sendMessage(Component.text("No arena with such name.").color(NamedTextColor.RED));
            return true;
        }

        GameManager gameManager = arenaToJoin.getGameManager();
        if (gameManager.isGameActive())
            playerSender.sendMessage(Component.text("Can't leave the queue because a game is already running."));
        else
            gameManager.getQueueManager().leave(playerSender);
        return true;
    }
}
