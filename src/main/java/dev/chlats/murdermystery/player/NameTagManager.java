package dev.chlats.murdermystery.player;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

public class NameTagManager {

    private final Scoreboard scoreboard;
    private Team hiddenNameTagTeam;

    public NameTagManager() {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        this.scoreboard = manager.getMainScoreboard();
        setupTeam();
    }

    private void setupTeam() {
        hiddenNameTagTeam = scoreboard.getTeam("hiddenNameTags");
        if (hiddenNameTagTeam == null) {
            hiddenNameTagTeam = scoreboard.registerNewTeam("hiddenNameTags");
        }
        hiddenNameTagTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
    }

    public void addPlayer(Player player) {
        hiddenNameTagTeam.addEntry(player.getName());
    }

    public void removePlayer(Player player) {
        hiddenNameTagTeam.removeEntry(player.getName());
    }
}
