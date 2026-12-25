package dev.chlats.murdermystery.game.state;

import dev.chlats.murdermystery.MurderMysteryPlugin;
import dev.chlats.murdermystery.game.GameManager;
import dev.chlats.murdermystery.game.QueueManager;
import dev.chlats.murdermystery.player.roles.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Skull;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ActiveState implements GameState, Listener {
    private MurderMysteryPlugin plugin;
    private final GameManager gameManager;

    public ActiveState(GameManager gameManager) {
        this.gameManager = gameManager;
        plugin = gameManager.getPlugin();
    }

    @Override
    public void onEnter() {
        Bukkit.getPluginManager().registerEvents(this, plugin);
        List<Player> queue = gameManager.getQueueManager().getQueue();
        List<Location> playerSpawns = gameManager.getPlayerSpawns();

        Collections.shuffle(queue);
        Collections.shuffle(playerSpawns);

        gameManager.assignRolesToPlayers(queue);

        // Teleport each player to a spawn location
        List<Location> spawnLocationsCopy = new ArrayList<>(playerSpawns);
        for (Player player : gameManager.getPlayerManager().getAlivePlayers()) {
            Location spawnLocation = spawnLocationsCopy.remove(0);
            player.teleport(spawnLocation);
            gameManager.getNameTagManager().addPlayer(player);
        }
        Bukkit.broadcast(Component.text("The game has started! The murderer has 5 minutes to kill everyone.").color(NamedTextColor.GREEN));

        // Item giving task
        new BukkitRunnable() {
            int countdown = 5;

            @Override
            public void run() {
                if (countdown > 0) {
                    Bukkit.broadcast(Component.text("The Murderer receives his sword in " + countdown + " ...").color(NamedTextColor.RED));
                    countdown--;
                } else {
                    Bukkit.broadcast(Component.text("The Murderer has received his sword!").color(NamedTextColor.RED));

                    // Give sword to murderer
                    Player murderer = gameManager.getPlayerManager().getMurderer();
                    if (murderer != null)
                        murderer.getInventory().addItem(Murderer.getSword());

                    // Give items to detective
                    Player detective = gameManager.getPlayerManager().getDetective();
                    if (detective != null)
                        detective.getInventory().addItem(Detective.getBow());

                    // Give golden apple to medic
                    Player medic = gameManager.getPlayerManager().getMedic();
                    if (medic != null)
                        medic.getInventory().addItem(Medic.getApple());

                    // Start the Jester sound scheduler
                    Player jester = gameManager.getPlayerManager().getJester();
                    if (jester != null) {
                        jester.getInventory().addItem(Jester.getCompass());
                        Jester.startJesterSounds(gameManager);
                        Jester.startCompassTargeting(gameManager, murderer, jester);
                    }

                    cancel();
                }
            }
        }.runTaskTimer(plugin, 100, 20); // 5 seconds delay, 1 second period
        gameManager.startGameTimer();
    }

    @Override
    public void onExit() {
        HandlerList.unregisterAll(this);
    }

    /*
     * Once the game starts, the following things should be examined:
     * - No player should be able to hit another player
     * - The death of a player should be cancelled
     * - A dead player should switch to spectator mode
     * - At the death location of a player, their skull should spawn.
     * - The murderer should be able to one-shot players using his sword.
     * - The detective should be able to one-shot players using his bow.
     * - The medic should be able to resurrect people using his apple.
     * - Arrow projectiles should disappear immediately if not hit a player.
     */

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        event.setCancelled(true);

        Player player = (Player) event.getEntity();
        Location deathLocation = player.getLocation();

        // Drop the player's items at the death location
        if (gameManager.getPlayerManager().isDetective(player)) {
            List<ItemStack> drops = event.getDrops();
            for (ItemStack item : drops) {
                if (item.getType().equals(Material.BOW))
                    player.getWorld().dropItemNaturally(deathLocation, item);
            }
        } else {
            Bukkit.broadcast(Component.text("A player has been eliminated.").color(NamedTextColor.GRAY));
        }

        // Save block state before the head placement
        gameManager.getBlockStateHelper().saveBlockState(deathLocation);

        // Create and place the player head at the death location
        deathLocation.getBlock().setType(Material.PLAYER_HEAD);
        BlockState state = deathLocation.getBlock().getState();
        if (state instanceof Skull) {
            Skull skull = (Skull) state;
            skull.setOwningPlayer(player);
            skull.update();
        }

        gameManager.eliminatePlayer(player);
    }

    @EventHandler
    public void onHit (EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();
        if (damager instanceof Arrow) {
            event.setDamage(1000000);

            Player player = (Player) event.getEntity();
            if (!gameManager.getPlayerManager().isMurderer(player)) {
                gameManager.getPlayerManager().getDetective().setHealth(0);
                gameManager.getPlayerManager().setRole(player, new Innocent());
            }
        } else if (event.getEntity() instanceof Player) {
            Player damagedPlayer = (Player) event.getEntity();

            // Check if the damager is a player
            if (event.getDamager() instanceof Player) {
                Player damagerPlayer = (Player) event.getDamager();

                // Check if the damager is the murderer and is holding an iron sword
                if (gameManager.getPlayerManager().isMurderer(damagerPlayer) && damagerPlayer.getInventory().getItemInMainHand().getType() == Material.IRON_SWORD) {
                    if (gameManager.getPlayerManager().isJester(damagedPlayer)) {
                        Jester jesterRole = (Jester) gameManager.getPlayerManager().getRole(damagedPlayer);
                        jesterRole.setKilledByMurderer(true);
                    }
                    return; // Do not cancel the event
                }

                // Cancel the event to prevent PvP in all other cases
                event.setCancelled(true);
            }
        }
    }

    // Event handling picking up detective's bow
    @EventHandler
    public void onPickup (EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if ((event.getItem().getItemStack().getType() == Material.BOW) && (gameManager.getPlayerManager().isMurderer(player) || gameManager.getPlayerManager().isJester(player))) {
                event.setCancelled(true);
            } else if (event.getItem().getItemStack().getType() == Material.BOW) {
                player.getInventory().setItem(9, new ItemStack(Material.ARROW));
                gameManager.getPlayerManager().setRole(player, new Detective());
                Bukkit.broadcast(Component.text("A player has picked up the bow and replaced the detective's role!").color(NamedTextColor.YELLOW));
            }
        }
    }

    // Event removing all arrows
    @EventHandler
    public void onProjectileHitEvent(ProjectileHitEvent event){
        Entity entity = event.getEntity();
        if (entity instanceof Arrow)
            entity.remove();
    }

    // Event preventing players from dropping items
    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        event.setCancelled(true);
    }

    // Event handling medic interaction with player skulls
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (gameManager.getPlayerManager().getMedic() != null) {
            if (!gameManager.getPlayerManager().isMedic(player)) return;
            if (item == null || item.getType() != Material.GOLDEN_APPLE) return;

            Block clickedBlock = event.getClickedBlock();
            if (clickedBlock == null || clickedBlock.getType() != Material.PLAYER_HEAD) return;

            BlockState blockState = clickedBlock.getState();
            if (!(blockState instanceof Skull)) return;

            Skull skull = (Skull) blockState;
            OfflinePlayer skullOwner = skull.getOwningPlayer();
            if (skullOwner == null) return;

            // Resurrect the player at the location of the head
            Location resurrectionLocation = clickedBlock.getLocation();
            gameManager.resurrectPlayer(skullOwner, resurrectionLocation);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        QueueManager queueManager = gameManager.getQueueManager();
        if(queueManager.isPlayerInQueue(event.getPlayer())) {
            queueManager.leave(event.getPlayer());
        }
    }

    @EventHandler
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) {
        event.message(Component.text(""));
    }

}
