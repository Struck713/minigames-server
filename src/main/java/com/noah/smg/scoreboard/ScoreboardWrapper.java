package com.noah.smg.scoreboard;

import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.List;

public class ScoreboardWrapper {

    @AllArgsConstructor
    public class ScoreboardLine {

        @Getter private int line;
        private ChatColor color;
        @Getter private Team team;

        public String getEntry() {
            return this.color.toString();
        }

    }

    public static final int MAX_LINES = 16;

    private Scoreboard scoreboard;
    private Objective objective;
    private List<ScoreboardLine> lines;
    private ScoreboardType type;

    public ScoreboardWrapper(ScoreboardType type) {
        this.lines = new ArrayList<>(MAX_LINES);
        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        this.setType(type);
    }

    public void update(PlayerData player) {
        this.type.update(this, player);
    }

    // load the board
    public void load(Player player) {
        player.setScoreboard(this.getScoreboard());
    }

    //some methods for board management
    public void setTitle(final String title) {
        this.objective.setDisplayName(title);
    }

//    private String getLineCoded(String line) {
//        String result;
//        for (result = line; this.modifies.contains(result); result += ChatColor.RESET) {}
//        return result.substring(0, Math.min(40, result.length()));
//    }

//    public void addLine(String line) {
//        if (this.lines.size() > MAX_LINES) {
//            throw new IndexOutOfBoundsException("You cannot add more than 16 lines.");
//        }
//
//        // update line
//        setLine(index, line);
//    }

    public void setBlank(int line) {
        this.setLine(line, " ");
    }

    public void setLine(int index, String string) {
        if (index < 0 || index >= MAX_LINES) {
            throw new IndexOutOfBoundsException("The index cannot be negative or higher than 15.");
        }

        ScoreboardLine line = this.getLine(index);
        if (line == null) return;
        this.objective.getScore(line.getEntry()).setScore(index);
        line.getTeam().setPrefix(string);
    }

    public void reset() {
        this.lines.forEach(line -> {
            line.getTeam().setPrefix("");
            this.scoreboard.resetScores(line.getEntry());
        });
    }

    public ScoreboardLine getLine(int num) {
        return this.lines.stream()
                .filter(line -> line.getLine() == num)
                .findFirst()
                .orElse(null);
    }

    public Team registerTeam(RankData data) {
        Team team = this.scoreboard.registerNewTeam(data.getName());
        String prefix = data.getPrefix();
        team.setPrefix(prefix.isEmpty() ? "" : prefix + " ");
        return team;
    }

    public void updateTeam(PlayerData playerData) {
        String name = playerData.getName();
        RankData rank = playerData.getRank();

        // check if they're on the right team
        Team team = this.scoreboard.getTeam(rank.getName());
        if (team == null) team = this.registerTeam(rank);
        if (team.hasEntry(name)) return;

        // not on the right team! remove and switch teams
        Team oldTeam = this.scoreboard.getEntryTeam(name);
        if (oldTeam != null) oldTeam.removeEntry(name);
        team.addEntry(name);
    }

    public void setType(ScoreboardType type) {
        this.reset();

        this.type = type;

        Objective otherObjective = this.scoreboard.getObjective(type.getName());
        this.objective = otherObjective == null ? this.scoreboard.registerNewObjective(type.getName(), "dummy") : otherObjective;
        this.objective.setDisplayName(type.getTitle());
        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        if (this.lines.isEmpty()) {
            for (int index = 0; index < MAX_LINES; index++) {
                ChatColor color = ChatColor.values()[index];
                Team team = this.scoreboard.registerNewTeam("line-" + index);
                team.addEntry(color.toString());
                this.lines.add(new ScoreboardLine(index, color, team));
            }
        }

        this.type.init(this);
    }

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

}
