package com.noah.mg.player;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticAdapter;
import com.noah.mg.database.Serializable;
import com.noah.mg.game.Game;
import com.noah.mg.hub.parkour.Parkour;
import com.noah.mg.scoreboard.ScoreboardType;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class SlimePlayer implements Serializable<SlimePlayer> {

    @AllArgsConstructor
    public enum Flags {

        EDIT("edit", false),
        HEAL("heal", true),
        FEED("feed", true),
        MUTED("muted", false);

        private final String name;
        private final boolean defaultValue;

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

    private final UUID uuid;
    private SlimeRank rank;
    @Setter private int coins;
    @Setter private int crates;

    private final SlimeLevel levels;

    @Setter private transient UUID reply;

    // refs
    @Setter private transient Player player;
    @Setter private transient Game game;
    @Setter private transient Parkour parkour;
    @Setter private transient int parkourCheckpoint;
    @Setter private transient List<Cosmetic> cosmetics;

    @Setter private transient List<Flags> flags;
    @Setter private transient ScoreboardWrapper scoreboardWrapper;

    public SlimePlayer(UUID uuid) {
        this.uuid = uuid;
        this.rank = SlimeRank.MEMBER;
        this.coins = 0;
        this.levels = new SlimeLevel(0, 0);
    }

    public void destroy() {
        this.player = null;
        this.game = null;
        this.parkour = null;
        this.cosmetics = null;
        this.scoreboardWrapper = null;
        this.flags.clear();
    }

    public UUID getUUID() { return this.uuid; }
    public SlimeLevel getLevels() { return this.levels; }

    public void setRank(SlimeRank rank) {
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

    public Player toBukkit() { return this.player; }
    public String getName() { return isOnline() ? this.player.getName() : this.uuid.toString().substring(0, 16); }
    public PlayerInventory getInventory() { return isOnline() ? this.player.getInventory() : null; }
    public void sendMessage(String message) { if (isOnline()) this.player.sendMessage(message); }
    public void sendMessage(BaseComponent message) { if (isOnline()) this.player.spigot().sendMessage(message); }
    public void teleport(Location location) { if (isOnline()) this.player.teleport(location); }
    public void kick(String reason) { if (isOnline()) this.player.kickPlayer(reason); }

    public String getDisplayName() {
        return getDisplayName(ChatColor.WHITE);
    }
    public String getDisplayName(ChatColor separator) {
        return this.rank.getDisplayName(this.getName(), separator);
    }

    public boolean isGame() { return this.game != null; }
    public boolean isOnline() { return this.player != null; }

    public void setActiveCosmetic(Cosmetic cosmetic) {
        Cosmetic.Type type = cosmetic.getType();
        this.getActiveCosmetics().stream()
                .filter(active -> cosmetic.getType() == type)
                .findFirst()
                .ifPresent(activeForType -> this.cosmetics.remove(activeForType));

        this.cosmetics.add(cosmetic);
        final CosmeticAdapter adapter = cosmetic.getAdapter();
        adapter.spawn(cosmetic, this);
    }

    public List<Cosmetic> getActiveCosmetics() {
        if (this.cosmetics == null) this.cosmetics = new ArrayList<>();
        return this.cosmetics;
    }

    public void setScoreboard(ScoreboardType type) {
        if (!isOnline()) return;
        if (this.scoreboardWrapper == null) {
            this.scoreboardWrapper = new ScoreboardWrapper(type);
            this.scoreboardWrapper.load(this.toBukkit());
            return;
        }
        this.scoreboardWrapper.setType(type);
    }

    @Override
    public Class<SlimePlayer> getType() {
        return SlimePlayer.class;
    }

}
