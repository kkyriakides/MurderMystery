package dev.chlats.murdermystery.player;

import dev.chlats.murdermystery.player.roles.*;
import org.bukkit.Location;

public class PlayerState {
    private boolean isAlive = true;
    private PlayerRole role;
    private Location deathLocation = null;

    public PlayerState(PlayerRole role) {
        this.role = role;
    }

    public boolean isMurderer() {
        return role instanceof Murderer;
    }

    public boolean isDetective() {
        return role instanceof Detective;
    }

    public boolean isMedic() {
        return role instanceof Medic;
    }

    public boolean isJester() {
        return role instanceof Jester;
    }

    public boolean isInnocent() {
        return role instanceof Innocent;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public PlayerRole getRole() {
        return role;
    }

    public Location getDeathLocation() {
        return deathLocation;
    }

    public void setAlive() {
        if (isAlive) return;

        isAlive = true;
        deathLocation = null;
    }

    public void setDead(Location deathLocation) {
        if (!isAlive) return;

        isAlive = false;
        this.deathLocation = deathLocation;
    }

    public void setRole(PlayerRole role) {
        this.role = role;
    }
}
