package com.noah.mg.game.games.tnttag;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.profile.PlayerProfile;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.cooldown.Cooldown;
import com.noah.mg.game.games.tnttag.kit.DefaultKit;
import com.noah.mg.game.games.tnttag.kit.JumperKit;
import com.noah.mg.game.games.tnttag.kit.SpeedDemonKit;
import com.noah.mg.game.kit.Kit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;

public class TNTTag extends Game {

    public static final UUID NOTCH_UUID = UUID.fromString("069a79f4-44e9-4726-a5be-fca90e38aaf5");
    public static final ItemBuilder TNT = new ItemBuilder(Material.TNT).name(ChatColor.RED + ChatColor.BOLD.toString() + "You are it.");
    public static final int MAX = 60;
    public static final int SCALE = 20;
    public static final int TAG_DELAY = 10;

    private SlimePlayer tagged;
    private Cooldown explosion;
    private int tagTime;
    private int cutoff;
    private int powerup;

    @Override
    public void load() {
        this.setName("TNT Tag");
        this.setShortName("TNT");
        this.setInformation(
                ChatColor.WHITE + "At the beginning of the game, a random tagger will be chosen.",
                ServerConstants.PRIMARY_COLOR + "As the tagger: " + ChatColor.RESET + "Don't blow up! Punch players to tag them.",
                ServerConstants.PRIMARY_COLOR + "As a runner: " + ChatColor.RESET + "Run from the tagger. Don't get tagged."
        );

        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(360);

        this.setGameScoreboard(new TNTTagScoreboard(this));
        this.setKitManager(new KitManager(
                this,
                new DefaultKit(),
                new SpeedDemonKit(),
                new JumperKit()
        ));
    }

    @Override
    public void start() {

        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = new ArrayList<>(map.getPoints());

        for (SlimePlayer player : this.getAlive()) {
            MapPoint point = RandomUtil.random(filePoints);
            player.teleport(point.toLocation(world));
            filePoints.remove(point);
        }

        this.tagged = null;
        this.tagTime = TAG_DELAY;
        this.cutoff = 1;
        this.powerup = 30;
        this.explosion = new Cooldown("Explosion", MAX, SCALE);
    }

    @Override
    public void preUpdate() {
        this.sendGameMessage("Someone will be tagged in " + ChatColor.WHITE + "10 seconds" + ChatColor.GRAY + ".");
    }

    @Override
    public void stop() {
    }

    @Override
    public void update() {
        if (getAlive().size() <= 1) {
            setState(State.ENDED);
            setWinners(this.getAlive());
            return;
        }

        if (this.tagTime >= 0) {
            --this.tagTime;
            if (this.tagTime == 0) {
                this.pickRandomTagger();
            }
            return;
        }

        //spawn a power up every 30 seconds
        if (this.powerup <= 0) {
            Location rand = RandomUtil.random(getMap().getPoints()).toLocation(getMap().getWorld());
            Block block = rand.clone().getBlock();

            block.setType(Material.PLAYER_HEAD);
            BlockState stateSkull = block.getState();
            stateSkull.update(true);

            Skull skull = (Skull)stateSkull;
            skull.setOwnerProfile(this.getSkullProfile());
            skull.update(true);

            sendGameMessage("A power up has spawned at " + ChatColor.WHITE + Lang.location(rand) + ChatColor.GRAY + "!");
            SoundUtil.sendAll(getPlayers(), Sound.ENTITY_ENDER_DRAGON_GROWL, 2f, 1f);
            this.powerup = 30;
        }

        this.sendGameActionBar(this.explosion.display(ChatColor.RED, ChatColor.WHITE));

        this.explosion.run();
        this.powerup--;
        if (this.explosion.isDone()) {
            Location location = this.tagged.toBukkit().getLocation();
            location.getWorld().spawnParticle(Particle.EXPLOSION, location, 10);
            SoundUtil.send(location, Sound.ENTITY_GENERIC_EXPLODE, 1, 1);
            this.cutoff++; // every explosion shortens the next fuse
            this.kill(this.tagged, "blew up!");
        }
    }

    @Override
    public void kill(SlimePlayer player, String reason) {
        this.dropTagIfHeldBy(player);
        super.kill(player, reason);
    }

    @Override
    public void leave(SlimePlayer data) {
        this.dropTagIfHeldBy(data);
    }

    /** Nobody can be left holding the tag once they are out, so a new tagger has to be picked. */
    private void dropTagIfHeldBy(SlimePlayer player) {
        if (!player.equals(this.tagged)) return;

        this.tagged = null;
        this.tagTime = TAG_DELAY;
        this.explosion = new Cooldown("Explosion", MAX / this.cutoff, SCALE);
    }

    @Override
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker, double damage) {
        if (this.tagged == null || attacker == null) return true;

        Player taggedBukkit = this.tagged.toBukkit();
        Player attackerBukkit = attacker.toBukkit();
        if (!attackerBukkit.equals(taggedBukkit)) return true;

        PlayerInventory inventory = taggedBukkit.getInventory();
        inventory.clear();
        inventory.setHelmet(null);

        this.pickTagger(player);

        SoundUtil.send(attackerBukkit, Sound.BLOCK_NOTE_BLOCK_PLING, 2, 1);
        SoundUtil.send(this.tagged.toBukkit(), Sound.BLOCK_NOTE_BLOCK_BASS, 2, 1);
        return true;
    }

    @Override
    public boolean playerInteractAtBlock(SlimePlayer player, Block block) {
        if (block.getType() == Material.PLAYER_HEAD) {
            Skull skull = (Skull)block.getState();
            PlayerProfile offlinePlayer = skull.getOwnerProfile();
            if (offlinePlayer == null) return true;
            if (!Objects.equals(offlinePlayer.getUniqueId(), NOTCH_UUID)) return true;

            Kit kit = this.getKitManager().get(player);
            player.sendMessage(Lang.get("TNT Tag", "The power up activated your %s kit!", kit.getName()));
            kit.activate(player);
            SoundUtil.send(player, Sound.ENTITY_PLAYER_LEVELUP, 2f, 1f);

            block.setType(Material.AIR);
            block.getState().update(true);
        }
        return false;
    }

    private void pickRandomTagger() {
        Random random = new Random();
        SlimePlayer randomPlayer = this.getAlive().get(random.nextInt(this.getAlive().size()));
        this.pickTagger(randomPlayer);
    }

    private void pickTagger(SlimePlayer data) {
        this.tagged = data;
        Player bukkitPlayer = data.toBukkit();
        this.sendGameMessage(ChatColor.WHITE + bukkitPlayer.getName() + ChatColor.GRAY + " is now it.");

        PlayerInventory inventory = bukkitPlayer.getInventory();
        inventory.clear();
        final ItemStack tnt = TNTTag.TNT.build();
        inventory.setHelmet(tnt);
        for (int i = 0; i<inventory.getSize(); i++) {
            inventory.setItem(i, tnt);
        }
    }

    private PlayerProfile skullProfile;

    private PlayerProfile getSkullProfile() {
        if (this.skullProfile == null) {
            this.skullProfile = Bukkit.createPlayerProfile(NOTCH_UUID);
            try {
                this.skullProfile.getTextures().setSkin(new URL("http://textures.minecraft.net/texture/94a04b32d2b7598f9dd8e23fb4015c69c3cd942a37a9ea84d06869f459f1"));
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }
        return this.skullProfile;
    }

    public SlimePlayer getTagged() {
        return tagged;
    }

    public int getTagTime() {
        return tagTime;
    }

    public int getExplodeTime() {
        return this.explosion.getTime();
    }

}
