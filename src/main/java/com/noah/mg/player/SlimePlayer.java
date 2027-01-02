package com.noah.mg.player;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.game.Game;
import com.noah.mg.hub.parkour.Parkour;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.scoreboard.ScoreboardType;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.SoundUtil;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class SlimePlayer {

    private final UUID uuid;
    // Volatile fields are also read by the async chat thread.
    private volatile SlimeRank rank;
    @Setter private int coins;
    @Setter private int crates;

    private final SlimeLevel levels;

    @Setter private transient UUID reply;

    // refs
    @Setter private transient volatile Player player;
    @Setter private transient volatile Game game;
    @Setter private transient Parkour parkour;
    @Setter private transient int parkourCheckpoint;
    private final transient Map<Cosmetic.Type, Cosmetic> activeCosmetics = new EnumMap<>(Cosmetic.Type.class);
    // Kept while online so that neither needs to be read back from the database.
    private final transient Map<Cosmetic.Type, String> storedCosmetics = new EnumMap<>(Cosmetic.Type.class);
    @Setter private transient StatisticsManager.TimeStatistics timeStatistics;

    @Setter private transient boolean edit;
    // volatile: chat reads it off the main thread
    @Setter private transient volatile Punishment mute;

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
        this.activeCosmetics.clear();
        this.scoreboardWrapper = null;
    }

    /** Rebuilds a player from stored values. Does not touch a Bukkit player, so it is safe offline. */
    public static SlimePlayer restore(UUID uuid, SlimeRank rank, int coins, int crates, int level, int exp) {
        SlimePlayer player = new SlimePlayer(uuid);
        player.rank = rank;
        player.coins = coins;
        player.crates = crates;
        player.levels.setLevel(level);
        player.levels.setExp(exp);
        return player;
    }

    /** A copy of the stored values, safe to hand to another thread. */
    public SlimePlayer snapshot() {
        return restore(this.uuid, this.rank, this.coins, this.crates, this.levels.getLevel(), this.levels.getExp());
    }

    public UUID getUUID() { return this.uuid; }
    public SlimeLevel getLevels() { return this.levels; }

    /** Adding 0 settles stored experience that already covers a level. */
    public void addExperience(int amount) {
        int levelsGained = this.levels.addExp(amount);
        this.refreshExperienceBar();
        if (levelsGained == 0 || !isOnline()) return;

        this.sendMessage(Lang.DIVIDER);
        this.sendMessage(" ");
        this.sendMessage(ChatColor.GREEN + ChatColor.BOLD.toString() + "Level up!");
        this.sendMessage(" ");
        this.sendMessage(ChatColor.GRAY + "You are now " + ChatColor.WHITE + "Level " + this.levels.getLevel() + ChatColor.GRAY + "!");
        if (this.levels.getLevel() < SlimeLevel.MAXIMUM_LEVEL) {
            this.sendMessage(ChatColor.GRAY + "You need " + ChatColor.WHITE + this.levels.getExpNeeded() + " exp" + ChatColor.GRAY + " to get to the next level.");
        }
        this.sendMessage(" ");
        this.sendMessage(Lang.DIVIDER);
        SoundUtil.send(this.player, Sound.ENTITY_PLAYER_LEVELUP);
    }

    public void refreshExperienceBar() {
        if (!isOnline() || this.levels.getLevel() < 0) return;
        this.player.setExp(this.levels.getProgress());
        this.player.setLevel(this.levels.getLevel());
    }

    public void setRank(SlimeRank rank) {
        this.rank = rank;
        this.toBukkit().updateCommands();
    }

    public Player toBukkit() { return this.player; }
    public String getName() {
        Player online = this.player;
        return online != null ? online.getName() : this.uuid.toString().substring(0, 16);
    }
    public PlayerInventory getInventory() { return isOnline() ? this.player.getInventory() : null; }
    public void sendMessage(String message) {
        Player online = this.player; // read once: the main thread clears it on quit
        if (online != null) online.sendMessage(message);
    }
    public void sendMessage(BaseComponent message) {
        Player online = this.player;
        if (online != null) online.spigot().sendMessage(message);
    }
    public void teleport(Location location) { if (isOnline()) this.player.teleport(location); }
    public void kick(String reason) { if (isOnline()) this.player.kickPlayer(reason); }

    public String getDisplayName() {
        return getDisplayName(ChatColor.WHITE);
    }
    public String getDisplayName(ChatColor separator) {
        return this.rank.getDisplayName(this.getName(), separator);
    }

    public boolean isMuted() {
        Punishment current = this.mute;
        return current != null && current.isActive(Instant.now());
    }
    public boolean isGame() { return this.game != null; }
    public boolean isOnline() { return this.player != null; }

    public void setActiveCosmetic(Cosmetic cosmetic) {
        Cosmetic replaced = this.activeCosmetics.remove(cosmetic.getType());
        if (replaced != null) replaced.getAdapter().destroy(replaced, this);

        // Recorded only once it has spawned, so one that fails is never destroyed or saved.
        cosmetic.getAdapter().spawn(cosmetic, this);
        this.activeCosmetics.put(cosmetic.getType(), cosmetic);
    }

    public Collection<Cosmetic> getActiveCosmetics() {
        return Collections.unmodifiableCollection(this.activeCosmetics.values());
    }

    public void destroyActiveCosmetics() {
        this.activeCosmetics.values().forEach(cosmetic -> cosmetic.getAdapter().destroy(cosmetic, this));
        this.activeCosmetics.clear();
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
    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof SlimePlayer player)) return false;
        return player.getUUID().equals(this.uuid);
    }

    @Override
    public int hashCode() {
        return this.uuid.hashCode();
    }

}
