package dev.chlats.murdermystery.game;

import dev.chlats.murdermystery.MurderMysteryPlugin;
import dev.chlats.murdermystery.player.PlayerManager;
import dev.chlats.murdermystery.player.PlayerState;
import dev.chlats.murdermystery.player.roles.*;
import dev.chlats.murdermystery.game.state.ActiveState;
import dev.chlats.murdermystery.game.state.EndingState;
import dev.chlats.murdermystery.game.state.GameState;
import dev.chlats.murdermystery.game.state.HubState;
import dev.chlats.murdermystery.player.NameTagManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class GameManager {

    private final MurderMysteryPlugin plugin;
    private final QueueManager queueManager;
    private final PlayerManager playerManager;
    private final List<Location> playerSpawns = new ArrayList<>();
    private final List<Location> goldSpawns = new ArrayList<>();
    private final BlockStateHelper blockStateHelper = new BlockStateHelper();
    private final NameTagManager nameTagManager = new NameTagManager();
    private GameState gameState = new HubState(this);
    private BukkitRunnable gameTimer;

    public GameManager(MurderMysteryPlugin plugin, QueueManager queueManager, PlayerManager playerManager) {
        this.plugin = plugin;
        this.queueManager = queueManager;
        this.playerManager = playerManager;
    }

    public void startGame() {
        setGameState(new ActiveState(this));
    }

    public void endGame() {
        setGameState(new EndingState(this));
    }

    public void startGameTimer() {
        gameTimer = new BukkitRunnable() {
            int timeLeft = 300;

            @Override
            public void run() {
                if(timeLeft <= 0) {
                    Bukkit.broadcast(Component.text("Time is up! The innocents win!").color(NamedTextColor.GREEN));
                    endGame();
                    cancel();
                } else {
                    switch (timeLeft) {
                        case 150:
                            Bukkit.broadcast(Component.text("2 minutes and 30 seconds remaining.").color(NamedTextColor.GOLD));
                            break;
                        case 60:
                        case 30:
                        case 10:
                        case 5:
                        case 4:
                        case 3:
                        case 2:
                        case 1:
                            Bukkit.broadcast(Component.text(timeLeft + " seconds remaining.").color(NamedTextColor.GOLD));
                            break;
                    }
                    timeLeft--;
                }
            }
        };
        gameTimer.runTaskTimer(plugin, 0, 20); // Run every second (20 ticks)
    }

    public void eliminatePlayer(Player player) {
        if (!playerManager.isAlive(player)) return;

        // Set the state of the player as dead
        playerManager.setDead(player, player.getLocation());

        // Check if any end-game conditions are met
        if (playerManager.isMurderer(player)) {
            Bukkit.broadcast(Component.text("The murderer has been killed! The innocents win!").color(NamedTextColor.GREEN));
            endGame();
        } else if (playerManager.getAlivePlayerCount() <= 1) {
            Bukkit.broadcast(Component.text("The murderer has killed everyone! The murderer wins!").color(NamedTextColor.RED));
            endGame();
        } else if (playerManager.getAlivePlayerCount() <= 2 && playerManager.isJesterAlive()) {
            Bukkit.broadcast(Component.text("The murderer has killed everyone! The murderer wins!").color(NamedTextColor.RED));
            endGame();
        } else if (playerManager.jesterGotKilledByMurderer()) {
            Bukkit.broadcast(Component.text("The Murderer has killed the Jester. The Jester wins!").color(NamedTextColor.RED));
            endGame();
        } else if (playerManager.isDetective(player)) {
            Bukkit.broadcast(Component.text("The detective has been killed! Pick up their bow to become the detective!").color(NamedTextColor.YELLOW));
            playerManager.setRole(player, null);
        }
    }

    public void resurrectPlayer(OfflinePlayer offlinePlayer, Location location) {
        if (!offlinePlayer.isOnline()) return;

        Player player = (Player) offlinePlayer.getPlayer();
        if (player == null || playerManager.isAlive(player)) return;

        blockStateHelper.restoreBlockState(playerManager.getDeathLocation(player));

        playerManager.setAlive(player);
        player.teleport(location);
        player.sendMessage(Component.text("You have been resurrected!").color(NamedTextColor.GREEN));

        Bukkit.broadcast(Component.text("A player has been resurrected!").color(NamedTextColor.GREEN));

        Player medic = playerManager.getMedic();
        medic.sendMessage(Component.text("You will be able to resurrect someone else in 30 seconds!").color(NamedTextColor.GREEN));

        medic.getInventory().remove(Material.GOLDEN_APPLE);

        Medic medicRole = (Medic) playerManager.getRole(medic);
        medicRole.startTimer(this, medic);
    }

    public void clearDroppedItems() {
        for (World world : Bukkit.getWorlds())
            for (Entity entity : world.getEntities())
                if (entity instanceof Item)
                    entity.remove();
    }

    public void assignRolesToPlayers(List<Player> players) {
        // Assign roles to each player
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            switch (i) {
                case 0:
                    playerManager.put(player, new PlayerState(new Murderer()));
                    break;
                case 1:
                    playerManager.put(player, new PlayerState(new Detective()));
                    break;
                case 2:
                    playerManager.put(player, new PlayerState(new Medic()));
                    break;
                case 3:
                    playerManager.put(player, new PlayerState(new Jester()));
                    break;
                default:
                    playerManager.put(player, new PlayerState(new Innocent()));
                    break;
            }
            playerManager.showRoles();
        }
    }

    public void addPlayerSpawn(Location location) {
        playerSpawns.add(location);
    }

    public void addPlayerSpawns(List<Location> locations) {
        playerSpawns.addAll(locations);
    }

    public void removePlayerSpawn(Location location) {
        playerSpawns.remove(location);
    }

    public void addGoldSpawn(Location location) {
        goldSpawns.add(location);
    }

    public void addGoldSpawns(List<Location> locations) {
        goldSpawns.addAll(locations);
    }

    public void removeGoldSpawn(Location location) {
        goldSpawns.remove(location);
    }

    public boolean isGameActive() {
        return gameState instanceof ActiveState;
    }

    public void clearGameData() {
        playerManager.clear();

        // Restore map state
        for (PlayerState state : playerManager.getPlayerStates().values()) {
            blockStateHelper.restoreBlockState(state.getDeathLocation());
        }

        blockStateHelper.clear();
    }

    public MurderMysteryPlugin getPlugin() {
        return plugin;
    }

    public QueueManager getQueueManager() {
        return queueManager;
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    public BlockStateHelper getBlockStateHelper() {
        return blockStateHelper;
    }

    public List<Location> getPlayerSpawns() {
        return Collections.unmodifiableList(playerSpawns);
    }

    public List<Location> getGoldSpawns() {
        return Collections.unmodifiableList(goldSpawns);
    }

    public void setGameState(GameState gameState) {
        // Exit from the previous game state
        if (this.gameState != null) this.gameState.onExit();

        // Enter on the new game state
        this.gameState = gameState;
        this.gameState.onEnter();
    }

    public NameTagManager getNameTagManager() {
        return nameTagManager;
    }

    public BukkitRunnable getGameTimer() {
        return gameTimer;
    }
}

