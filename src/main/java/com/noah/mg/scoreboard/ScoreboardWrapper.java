package com.noah.mg.scoreboard;

import com.noah.mg.ServerConstants;
import com.noah.mg.player.SlimePlayer;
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
import java.util.function.Consumer;

public class ScoreboardWrapper {

    public static final String BLANK = " ";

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

    public void update(SlimePlayer player) {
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

    public void setBlank(int line) {
        this.setLine(line, ScoreboardWrapper.BLANK);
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

    public void updateTeam(SlimePlayer playerData) { this.type.team(this, playerData); }

    /** Moves a player's name to a team, leaving whichever they were on. */
    public Team joinTeam(String teamName, String playerName, Consumer<Team> setUpNewTeam) {
        Team team = this.scoreboard.getTeam(teamName);
        if (team == null) {
            team = this.scoreboard.registerNewTeam(teamName);
            setUpNewTeam.accept(team);
        }
        if (team.hasEntry(playerName)) return team;

        Team oldTeam = this.scoreboard.getEntryTeam(playerName);
        if (oldTeam != null) oldTeam.removeEntry(playerName);
        team.addEntry(playerName);
        return team;
    }

    public void resetTeams() {
        this.scoreboard.getTeams().forEach(team -> {
            if (lines.stream().anyMatch(line -> line.getTeam().equals(team))) return;
            team.unregister();
        });
    }

    public void setType(ScoreboardType type) {
        this.reset();

        this.type = type;

        Objective otherObjective = this.scoreboard.getObjective(type.getName());
        this.objective = otherObjective == null ? this.scoreboard.registerNewObjective(type.getName(), "dummy") : otherObjective;
        this.objective.setDisplayName(ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + type.getTitle());
        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        if (this.lines.isEmpty()) {
            for (int index = 0; index < MAX_LINES; index++) {
                ChatColor color = ChatColor.values()[index];
                Team team = this.scoreboard.registerNewTeam("line-" + index);
                team.addEntry(color.toString());
                this.lines.add(new ScoreboardLine(index, color, team));
            }
        }

        List<String> defaults = this.type.init();
        int lines = defaults.size();
        for (int lineNumber = 0; lineNumber < lines; lineNumber++) this.setLine(lines - lineNumber, defaults.get(lineNumber));
    }

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

}
