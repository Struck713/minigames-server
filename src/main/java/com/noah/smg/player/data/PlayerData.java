package com.noah.smg.player.data;

import com.noah.smg.database.Serializable;
import com.noah.smg.game.Game;
import com.noah.smg.hub.entity.pets.Pet;
import com.noah.smg.hub.parkour.Parkour;
import com.noah.smg.scoreboard.ScoreboardType;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class PlayerData implements Serializable<PlayerData> {

    @AllArgsConstructor
    public enum Flags {

        EDIT("edit", false),
        HEAL("heal", true),
        FEED("feed", true);

//        ADMIN_MESSAGES("messages", false),
//        ADMIN_COMMANDS("commands", false);

        private String name;
        private boolean defaultValue;

        public String getName() { return this.name; }
        public boolean getDefault() { return this.defaultValue; }

        public static List<Flags> defaults() {
            List<Flags> flags = new ArrayList<>();
            for (Flags flag : values()) {
                if (flag.getDefault()) flags.add(flag);
            }
            return flags;
        }

    }

    @Accessors(fluent = true) private UUID uuid;
    private Ranks rank;
    @Setter private int coins;

    private FriendData friends;
    private LevelData levels;

    // refs
    @Setter private transient Player player;
    @Setter private transient Game game;
    @Setter private transient Parkour parkour;
    @Setter private transient Pet pet;

    @Setter private transient List<Flags> flags;
    @Setter private transient ScoreboardWrapper scoreboardWrapper;

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.rank = Ranks.MEMBER;
        this.coins = 0;
        this.levels = new LevelData(0, 0);
    }

    public void destroy() {
        this.player = null;
        this.game = null;
        this.parkour = null;
        this.pet = null;
        this.scoreboardWrapper = null;
        this.flags.clear();
    }

    public UUID getUUID() { return this.uuid; }
    public LevelData getLevels() { return this.levels; }

    public void setRank(Ranks rank) {
        this.rank = rank;
        this.toBukkit().updateCommands();
    }

    public void setDefaultFlag(Flags... flags) {
        for (Flags flag : flags) this.setFlag(flag, flag.getDefault());
    }

    public boolean getFlag(Flags flag) {
        return this.flags.contains(flag);
    }

    public void setFlag(Flags flag, boolean value) {
        if (value) {
            if (!this.flags.contains(flag)) this.flags.add(flag);
            return;
        }

        this.flags.remove(flag);
    }

    public Player toBukkit() {
        return this.player;
    }
    public String getName() { return this.player.getName(); }
    public void sendMessage(String message) {
        this.player.sendMessage(message);
    }
    public void teleport(Location location) {
        this.player.teleport(location);
    }

    public String getDisplayName() {
        return getDisplayName(ChatColor.WHITE);
    }
    public String getDisplayName(ChatColor seperator) {
        String name = this.getName();
        if (this.rank == Ranks.MEMBER) return ChatColor.GRAY + name;
        return this.rank.getPrefix() + seperator.toString() + " " + name;
    }

    public boolean isGame() {
        return this.game != null;
    }

    public void setScoreboard(ScoreboardType type) {
        if (this.scoreboardWrapper == null) {
            this.scoreboardWrapper = new ScoreboardWrapper(type);
            this.scoreboardWrapper.load(this.toBukkit());
            return;
        }
        this.scoreboardWrapper.setType(type);
    }

    @Override
    public Class<PlayerData> getType() {
        return PlayerData.class;
    }

    //    public void loadPermissions(Hub plugin, List<String> permissions) {
//        if (this.permissionAttachment != null) this.permissionAttachment.remove();
//        this.permissionAttachment = getPlayer().addAttachment(plugin);
//        permissions.forEach(permission -> this.permissionAttachment.setPermission(permission, true));
//    }

}
