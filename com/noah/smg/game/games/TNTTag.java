package com.noah.smg.game.games;

import com.noah.smg.game.Game;
import com.noah.smg.game.GameState;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.util.ItemBuilder;
import com.noah.smg.util.RandomUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.Random;

public class TNTTag extends Game {
    public static final ItemBuilder TNT;

    static {
        TNT = new ItemBuilder(Material.TNT).name(ChatColor.RED + "Super TNT");
    }

    private PlayerManager playerManager;
    private ConnectedPlayer tagged;
    private int tagTime;
    private int cutoff;
    private int explodeTime;

    public TNTTag(final PlayerManager playerManager) {
        this.playerManager = playerManager;
        this.setName("TNTTag");
        this.setShortName("TNT");
        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(360);
    }

    @Override
    public void load() {
    }

    @Override
    public void start() {
        final Map map = this.getSelectedMap();
        final ArrayList<MapPoint> filePoints = map.getPoints();
        final MapPoint a = filePoints.get(0);
        final MapPoint b = filePoints.get(1);
        for (final ConnectedPlayer player : this.getAlive()) {
            final MapPoint rand = RandomUtil.randomPoint(a, b);
            final World world = map.getWorld();
            final Location location = rand.toLocation(world);
            final double y = world.getHighestBlockYAt(location);
            location.setY(y);
            player.getPlayer().teleport(location);
        }
        this.tagTime = 10;
        this.cutoff = 1;
        this.explodeTime = 60;
        this.sendGameMessage("Someone will be tagged in " + ChatColor.WHITE + "10 seconds" + ChatColor.GRAY + ".");
    }

    @Override
    public void update() {
        if (this.tagTime >= 0) {
            --this.tagTime;
            if (this.tagTime == 0) {
                this.pickRandomTagger();
            }
            return;
        }
        final String timeLeft = StringUtils.repeat("|", this.explodeTime / this.cutoff);
        final String overall = StringUtils.repeat("|", 60 - this.explodeTime / this.cutoff);
        this.sendGameActionBar(ChatColor.YELLOW + timeLeft + ChatColor.WHITE + overall);
        --this.explodeTime;
        if (this.explodeTime % 10 == 0) {
        }
        if (this.explodeTime <= 0) {
            this.kill(this.tagged, "blew up!");
            this.pickRandomTagger();
            ++this.cutoff;
            this.explodeTime = 60 / this.cutoff;
        }
        if (this.getAlive().size() <= 1) {
            this.setGameState(GameState.ENDED);
        }
    }

    @Override
    public boolean playerHitPlayer(final Player player, final Player attacked) {
        final Player taggedBukkit = this.tagged.getPlayer();
        final PlayerInventory inventory = taggedBukkit.getInventory();
        inventory.clear();
        inventory.setHelmet(null);
        if (player == taggedBukkit) {
            this.tagged = this.playerManager.getByPlayer(attacked);
            this.sendGameMessage(ChatColor.WHITE + attacked.getName() + ChatColor.GRAY + " is now it.");
            final Player bukkitPlayer = this.tagged.getPlayer();
            final PlayerInventory taggedInventory = bukkitPlayer.getInventory();
            taggedInventory.clear();
            final ItemStack tnt = TNTTag.TNT.build();
            taggedInventory.setHelmet(tnt);
            taggedInventory.setItem(8, tnt);
        }
        return true;
    }

    public void pickRandomTagger() {
        final Random random = new Random();
        final ConnectedPlayer randomPlayer = this.getPlayers().get(random.nextInt(this.getPlayers().size()));
        this.tagged = randomPlayer;
        final Player bukkitPlayer = randomPlayer.getPlayer();
        this.sendGameMessage(ChatColor.WHITE + bukkitPlayer.getName() + ChatColor.GRAY + " is now it. Run!");
        final PlayerInventory inventory = bukkitPlayer.getInventory();
        inventory.clear();
        final ItemStack tnt = TNTTag.TNT.build();
        inventory.setHelmet(tnt);
        inventory.setItem(8, tnt);
    }

    @Override
    public void stop() {
    }
}
