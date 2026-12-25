package dev.chlats.murdermystery.player;

import dev.chlats.murdermystery.MurderMysteryPlugin;
import dev.chlats.murdermystery.player.roles.Jester;
import dev.chlats.murdermystery.player.roles.PlayerRole;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;

public class PlayerManager {
    MurderMysteryPlugin plugin;
    private final Map<Player, PlayerState> playerStates = new HashMap<>();

    public PlayerManager(MurderMysteryPlugin plugin) {
        this.plugin = plugin;
    }

    public void put(Player player, PlayerState state) {
        playerStates.put(player, state);
    }

    public int getAlivePlayerCount() {
        int counter = 0;
        for (PlayerState state : playerStates.values())
            if (state.isAlive())
                counter++;
        return counter;
    }

    public boolean isMurderer(Player player) {
        return playerStates.get(player).isMurderer();
    }

    public boolean isDetective(Player player) {
        return playerStates.get(player).isDetective();
    }

    public boolean isMedic(Player player) {
        return playerStates.get(player).isMedic();
    }

    public boolean isJester(Player player) {
        return playerStates.get(player).isJester();
    }

    public boolean isInnocent(Player player) {
        return playerStates.get(player).isInnocent();
    }

    public boolean isAlive(Player player) {
        return playerStates.get(player).isAlive();
    }

    public boolean isMurdererAlive() {
        return isAlive(getMurderer());
    }

    public boolean isDetectiveAlive() {
        return isAlive(getDetective());
    }

    public boolean isMedicAlive() {
        return isAlive(getMedic());
    }

    public boolean isJesterAlive() {
        return isAlive(getJester());
    }

    // Returns true if there's at least one innocent alive
    public boolean areInnocentsAlive() {
        for (Player player : getInnocents())
            if (isAlive(player))
                return true;
        return false;
    }

    public boolean jesterGotKilledByMurderer() {
        Player jester = getJester();
        Jester jesterRole = (Jester) getRole(jester);
        return jesterRole.gotKilledByMurderer();
    }

    public void showRoles() {
        for (Player player : playerStates.keySet())
            playerStates.get(player).getRole().showRole(player);
    }

    public void clear() {
        playerStates.clear();
    }

    public PlayerRole getRole(Player player) {
        return playerStates.get(player).getRole();
    }

    public Player getMurderer() {
        for (Player player : playerStates.keySet())
            if (isMurderer(player))
                return player;
        return null;
    }

    public Player getDetective() {
        for (Player player : playerStates.keySet())
            if (isDetective(player))
                return player;
        return null;
    }

    public Player getMedic() {
        for (Player player : playerStates.keySet())
            if (isMedic(player))
                return player;
        return null;
    }

    public Player getJester() {
        for (Player player : playerStates.keySet())
            if (isJester(player))
                return player;
        return null;
    }

    public List<Player> getInnocents() {
        List<Player> innocents = new ArrayList<>();
        for (Player player : playerStates.keySet())
            if (isInnocent(player))
                innocents.add(player);
        return innocents;
    }

    public List<Player> getAlivePlayers() {
        List<Player> alivePlayers = new ArrayList<>();
        for (Player player : playerStates.keySet())
            if (isAlive(player))
                alivePlayers.add(player);
        return Collections.unmodifiableList(alivePlayers);
    }

    public List<Player> getDeadPlayers() {
        List<Player> deadPlayers = new ArrayList<>();
        for (Player player : playerStates.keySet())
            if (!isAlive(player))
                deadPlayers.add(player);
        return Collections.unmodifiableList(deadPlayers);
    }

    public List<Player> getInGamePlayers() {
        return Collections.unmodifiableList(new ArrayList<>(playerStates.keySet()));
    }

    public Location getDeathLocation(Player player) {
        return playerStates.get(player).getDeathLocation();
    }

    public void setAlive(Player player) {
        if (isAlive(player)) return; // Player is already alive

        playerStates.get(player).setAlive();
        player.setGameMode(GameMode.ADVENTURE);
    }

    public void setDead(Player player, Location deathLocation) {
        if (!isAlive(player)) return; // Player is already dead

        playerStates.get(player).setDead(deathLocation);
        player.getInventory().clear();
        player.setGameMode(GameMode.SPECTATOR);
    }

    public void setRole(Player player, PlayerRole role) {
        playerStates.get(player).setRole(role);
    }

    public Map<Player, PlayerState> getPlayerStates() {
        return Collections.unmodifiableMap(playerStates);
    }
}
