package com.noah.smg.scoreboard;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.List;

public class ScoreboardWrapper {
    public static final int MAX_LINES = 16;
    private final Scoreboard scoreboard;
    private final Objective objective;
    private final List<String> modifies;

    public ScoreboardWrapper(final String title) {
        this.modifies = new ArrayList<String>(16);
        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        (this.objective = this.scoreboard.registerNewObjective(title, "dummy")).setDisplayName(title);
        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);
    }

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

    public void addBlankSpace() {
        this.addLine(" ");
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

    public void load(final Player player) {
        player.setScoreboard(this.getScoreboard());
    }

    public void initLobby() {
        this.addLine(ChatColor.YELLOW + "play.smg.com");
        this.addLine(ChatColor.BLUE + " ");
        this.addLine("Exp: " + ChatColor.YELLOW + "0");
        this.addLine("Level: " + ChatColor.YELLOW + "0");
        this.addLine(ChatColor.RED + " ");
        this.addLine("Coins: " + ChatColor.YELLOW + "0");
        this.addLine(ChatColor.YELLOW + " ");
        this.addLine("Rank: " + ChatColor.YELLOW + "Member");
        this.addLine("Name: " + ChatColor.YELLOW + "Name");
        this.addLine(ChatColor.GREEN + " ");
    }

    public void initGameLobby() {
        this.addLine(ChatColor.YELLOW + "play.smg.com");
        this.addLine(ChatColor.BLUE + " ");
        this.addLine("Exp: " + ChatColor.YELLOW + "0");
        this.addLine("Level: " + ChatColor.YELLOW + "0");
        this.addLine(ChatColor.RED + " ");
        this.addLine("Coins: " + ChatColor.YELLOW + "0");
        this.addLine(ChatColor.BLACK + " ");
        this.addLine("Kit: " + ChatColor.YELLOW + "Kit");
        this.addLine("Map: " + ChatColor.YELLOW + "None");
        this.addLine(ChatColor.YELLOW + " ");
        this.addLine("Rank: " + ChatColor.YELLOW + "Member");
        this.addLine("Name: " + ChatColor.YELLOW + "Name");
        this.addLine(ChatColor.GREEN + " ");
        this.addLine(ChatColor.GRAY + "Waiting for players...");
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
