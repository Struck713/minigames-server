package com.noah.smg.scoreboard;

import com.noah.smg.ServerConstants;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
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
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ScoreboardWrapper {

    public static final String BLANK = " ";

    private static final List<String> ANIMATION = Arrays.asList(
            "&x&0&8&e&7&8&4&l", "&x&0&8&d&f&7&9&l", "&x&0&9&d&8&6&e&l",
            "&x&0&9&d&0&6&2&l", "&x&0&9&c&8&5&7&l", "&x&0&a&c&1&4&c&l",
            "&x&0&a&b&9&4&1&l", "&x&0&a&b&1&3&5&l", "&x&0&b&a&a&2&a&l",
            "&x&0&b&a&2&1&f&l", "&x&0&b&a&a&2&a&l", "&x&0&a&b&1&3&5&l",
            "&x&0&a&b&9&4&1&l", "&x&0&a&c&1&4&c&l", "&x&0&9&c&8&5&7&l",
            "&x&0&9&d&0&6&2&l", "&x&0&9&d&8&6&e&l", "&x&0&8&d&f&7&9&l",
            "&x&0&8&e&7&8&4&l"
    ).stream().map(string -> ChatColor.translateAlternateColorCodes('&', string)).collect(Collectors.toList());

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

    private boolean animated;
    private int animationIndex;

    public ScoreboardWrapper(ScoreboardType type) {
        this.lines = new ArrayList<>(MAX_LINES);
        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        this.animationIndex = 0;
        this.animated = false;
        this.setType(type);
    }

    public void update(PlayerData player) {
        this.type.update(this, player);
    }

    public void animate() {
        this.animationIndex++;
        if (this.animationIndex >= ANIMATION.size()) this.animationIndex = 0;
        this.setTitle(ANIMATION.get(this.animationIndex) + this.type.getTitle());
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

    public Team registerTeam(Ranks data) {
        Team team = this.scoreboard.registerNewTeam(data.getName());
        String prefix = data.getPrefix();
        team.setPrefix(prefix.isEmpty() ? "" : prefix + " ");
        return team;
    }

    public void updateTeam(PlayerData playerData) {
        String name = playerData.getName();
        Ranks rank = playerData.getRank();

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

        // "", "", ""

        List<String> defaults = this.type.init();
        int lines = defaults.size();
        for (int lineNumber = 0; lineNumber < lines; lineNumber++) this.setLine(lines - lineNumber, defaults.get(lineNumber));
    }

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

}
