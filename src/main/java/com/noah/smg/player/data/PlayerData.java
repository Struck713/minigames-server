package com.noah.smg.player.data;

import com.noah.smg.Hub;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.LobbyScoreboard;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.checkerframework.checker.units.qual.A;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class PlayerData {

    @AllArgsConstructor
    public enum Flags {

        EDIT("edit", false), HEAL("heal", true), FEED("feed", true), GAME("game", false);

        private String name;
        private boolean defaultValue;

        public String getName() {
            return this.name;
        }

        public boolean getDefault() {
            return this.defaultValue;
        }

        public static void apply(Map<String, Boolean> flags) {
            for (Flags flag : values()) flags.put(flag.getName(), flag.getDefault());
        }

    }

    @Accessors(fluent = true) private UUID uuid;
    @Setter private RankData rank;
    @Setter private int coins;

    private LevelData levels;

    @Setter private transient Map<String, Boolean> flags;
    @Setter private transient ScoreboardWrapper scoreboardWrapper;

    public PlayerData(UUID uuid,
                      RankData rank,
                      int coins,
                      LevelData levels) {
        this.uuid = uuid;
        this.rank = rank;
        this.coins = coins;

        this.flags = new HashMap<>();
        Flags.apply(this.flags);

        this.levels = levels;

        this.scoreboardWrapper = new LobbyScoreboard();
        final Player player = this.getPlayer();
        this.scoreboardWrapper.load(player);
    }

    public UUID getUUID() { return this.uuid; }
    public LevelData getLevels() { return this.levels; }

    public void setFlag(Flags flag, boolean value) { this.flags.put(flag.getName(), value); }
    public boolean getFlag(Flags flag) { return this.flags.getOrDefault(flag.getName(), false); }

    public Player getPlayer() {
        return Bukkit.getPlayer(this.uuid);
    }

    public String getDisplayName() {
        return getDisplayName(ChatColor.WHITE);
    }
    public String getDisplayName(ChatColor seperator) {
        final Player player = Bukkit.getPlayer(this.uuid);
        final String name = player.getName();
        if (this.rank == RankData.MEMBER) {
            return ChatColor.GRAY + name;
        }
        return this.rank.getPrefix() + seperator.toString() + " " + name;
    }

    public Document serialize() {
        String rawJson = Hub.GSON.toJson(this);
        return Document.parse(rawJson);
    }

}
