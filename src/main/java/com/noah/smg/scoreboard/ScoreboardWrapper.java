package com.noah.smg.scoreboard;

import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.ServerConstants;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.List;

public abstract class ScoreboardWrapper {

    public static final int MAX_LINES = 16;

    private Scoreboard scoreboard;
    private Objective objective;
    private List<String> modifies;

    public ScoreboardWrapper(String name, String title) {
        this.modifies = new ArrayList<>(16);
        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        this.objective = this.scoreboard.registerNewObjective(name, "dummy");
        this.objective.setDisplayName(title);
        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        this.init();

    }

    //abstract methods
    public abstract void init();
    public abstract void update(PlayerData player);

    // load the board
    public void load(final Player player) {
        player.setScoreboard(this.getScoreboard());
    }

    //some methods for board management
    public void setTitle(final String title) {
        this.objective.setDisplayName(title);
    }

    private String getLineCoded(final String line) {
        String result;
        for (result = line; this.modifies.contains(result); result += ChatColor.RESET) {
        }
        return result.substring(0, Math.min(40, result.length()));
    }

    public void addLine(final String line) {
        if (this.modifies.size() > 16) {
            throw new IndexOutOfBoundsException("You cannot add more than 16 lines.");
        }
        final String modified = this.getLineCoded(line);
        this.modifies.add(modified);
        this.objective.getScore(modified).setScore(this.modifies.size());
    }

    private int colorIndex = 0;
    private int colorBalance = 1;

    /**
     *
     * Minecraft scoreboards do not allow multiple lines to contain
     * the same amount of data, we get around this by adding invisible
     * characters (and a space) to the line to make it seem like it is
     * blank.
     *
     */
    public void addBlankSpace() {
        ChatColor[] colors = ChatColor.values();
        if (colorBalance >= 10) {
            colorIndex = 0;
            colorBalance++;
        }
        this.addLine(StringUtils.repeat(colors[colorIndex].toString(), colorBalance) + " ");
        colorIndex++;
    }


    public void setLine(final int index, final String line) {
        if (index < 0 || index >= 16) {
            throw new IndexOutOfBoundsException("The index cannot be negative or higher than 15.");
        }
        final String oldModified = this.modifies.get(index);
        this.scoreboard.resetScores(oldModified);
        final String modified = this.getLineCoded(line);
        this.modifies.set(index, modified);
        this.objective.getScore(modified).setScore(index + 1);

    }

    public void teamRegister() {
        RankData.forEach(data -> {
            Team team = this.scoreboard.getTeam(data.getName());
            if (team != null) return;
            team = this.scoreboard.registerNewTeam(data.getName());
            team.setPrefix(data.getPrefix() + " ");
        });
    }

    public void teamUpdate(PlayerData playerData) {
        String name = playerData.getName();
        RankData rank = playerData.getRank();

        // check if they're on the right team
        Team team = this.scoreboard.getTeam(rank.getName());
        if (team.hasEntry(name)) return;

        // not on the right team! remove and switch teams
        Team oldTeam = this.scoreboard.getEntryTeam(name);
        if (oldTeam != null) oldTeam.removeEntry(name);
        team.addEntry(name);
    }

    public String formatLine(final String label, final String value) {
        return label + ": " + ServerConstants.PRIMARY_COLOR + value;
    }

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    @Override
    public String toString() {
        String out = "";
        final int i = 0;
        for (final String string : this.modifies) {
            out = out + -(i + 1) + ")-> " + string + ";\n";
        }
        return out;
    }
}
