package dev.chlats.murdermystery.commands;

import dev.chlats.murdermystery.MurderMysteryPlugin;
import dev.chlats.murdermystery.arena.Arena;
import dev.chlats.murdermystery.arena.ArenaGenerator;
import dev.chlats.murdermystery.arena.ArenaManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class ArenaCreateCommand implements CommandExecutor {
    private final MurderMysteryPlugin plugin;
    private final ArenaManager arenaManager;

    public ArenaCreateCommand(MurderMysteryPlugin plugin, ArenaManager arenaManager) {
        this.plugin = plugin;
        this.arenaManager = arenaManager;
    }

    @SuppressWarnings("ExtractMethodRecommender")
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage(Component.text("Only players can execute this command."));
            return true;
        }

        Player playerSender = (Player) commandSender;
        if (!command.getName().equalsIgnoreCase("murdermystery")) return false;
        if (args.length != 12) {
            playerSender.sendMessage(Component.text("Invalid number of arguments! Try /mm help."));
            return true;
        }
        if (!args[0].equalsIgnoreCase("arena")) return false;
        if (!args[1].equalsIgnoreCase("create")) return false;

        try {
            String name = args[2];
            int xLobby = Integer.parseInt(args[3]);
            int yLobby = Integer.parseInt(args[4]);
            int zLobby = Integer.parseInt(args[5]);
            int xCenter = Integer.parseInt(args[6]);
            int yCenter = Integer.parseInt(args[7]);
            int zCenter = Integer.parseInt(args[8]);
            int length = Integer.parseInt(args[9]);
            int width = Integer.parseInt(args[10]);
            int height = Integer.parseInt(args[11]);

            Location lobbySpawn = new Location(playerSender.getWorld(), xLobby, yLobby, zLobby);
            Location center = new Location(playerSender.getWorld(), xCenter, yCenter, zCenter);

            ArenaGenerator arenaGenerator = new ArenaGenerator(plugin);
            Arena newArena = arenaGenerator.createArena(name, lobbySpawn, center, width, length, height);
            arenaManager.add(newArena);
        } catch (NumberFormatException exception) {
            playerSender.sendMessage(Component.text("Invalid argument type! Try /mm help."));
            return false;
        }

        return true;
    }
}
