package com.noah.mg.player;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticAdapter;
import com.noah.mg.game.Game;
import com.noah.mg.hub.parkour.Parkour;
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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class SlimePlayer {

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

    @Setter private transient boolean edit;
    @Setter private transient boolean muted;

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
    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof SlimePlayer player)) return false;
        return player.getUUID().equals(this.uuid);
    }

}
