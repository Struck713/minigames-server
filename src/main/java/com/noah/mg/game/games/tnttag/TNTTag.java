package com.noah.mg.game.games.tnttag;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.games.tnttag.kit.DefaultKit;
import com.noah.mg.game.games.tnttag.kit.JumperKit;
import com.noah.mg.game.games.tnttag.kit.SpeedDemonKit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.profile.PlayerProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class TNTTag extends Game {

    public enum Powerup {

        SPEED("Speed", PotionEffectType.SPEED, 2, 5, UUID.fromString("e32745cc-eadf-4d6f-aa6e-27b628fa9efd")),
        JUMP("Jump", PotionEffectType.JUMP, 3, 7, UUID.fromString("7c36efe1-deba-4733-884c-5f51528e8bf3"));

        private String name;
        private PotionEffectType type;
        private int amplifier;
        private int time;
        private UUID uuid;

        Powerup(String name, PotionEffectType type, int amplifier, int time, UUID uuid) {
            this.name = name;
            this.type = type;
            this.amplifier = amplifier;
            this.time = time;
            this.uuid = uuid;
        }

        public PotionEffect getEffect() {
            return type.createEffect(time * 20, amplifier);
        }

        public UUID getHeadData() {
            return uuid;
        }

        public String getName() {
            return name;
        }

        public static Powerup getByUUID(UUID uuid) {
            for (Powerup powerup : values()) {
                if (powerup.getHeadData().equals(uuid)) {
                    return powerup;
                }
            }
            return null;
        }


    }

    public static final ItemBuilder TNT = new ItemBuilder(Material.TNT).name(ChatColor.RED + ChatColor.BOLD.toString() + "You are it.");
    public static final int MAX_BARS = 20;

    private PlayerData tagged;
    private int tagTime;
    private int cutoff;
    private int explodeTime;
    private int explodeTimeMax;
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

        Map map = this.getSelectedMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = new ArrayList<>(map.getPoints());

        for (PlayerData player : this.getAlive()) {
            MapPoint point = RandomUtil.random(filePoints);
            player.teleport(point.toLocation(world));
            filePoints.remove(point);
        }

        this.tagged = null;
        this.tagTime = 10;
        this.cutoff = 1;
        this.explodeTime = 60;
        this.explodeTimeMax = this.explodeTime;
        this.powerup = 30;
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
        if (powerup <= 0) {
            Location rand = RandomUtil.random(getSelectedMap().getPoints()).toLocation(getSelectedMap().getWorld());
            Block block = rand.clone().getBlock();

            Powerup[] powers = Powerup.values();
            Powerup powerup = powers[RandomUtil.random(0, powers.length)];

            block.setType(Material.PLAYER_HEAD);
            BlockState stateSkull = block.getState();
            stateSkull.update(true);

            Skull skull = (Skull)stateSkull;
            skull.setOwningPlayer(Bukkit.getOfflinePlayer(powerup.getHeadData()));
            skull.update(true);

            sendGameMessage("A power up has spawned at " + ChatColor.WHITE + Lang.location(rand) + ChatColor.GRAY + "!");
            SoundUtil.sendAll(getPlayers(), Sound.ENTITY_ENDER_DRAGON_GROWL, 2f, 1f);
            this.powerup = 30;
        }

        int percent = (int) ((this.explodeTime / (double)this.explodeTimeMax) * MAX_BARS);
        int overallPercent = MAX_BARS - percent;
        final String timeLeft = StringUtils.repeat("▬", percent);
        final String overall = StringUtils.repeat("▬", overallPercent);
        this.sendGameActionBar(ChatColor.WHITE + "Explosion" + ChatColor.GRAY + " | " + ChatColor.RED + timeLeft + ChatColor.WHITE + overall + ChatColor.GRAY + " | " + ChatColor.WHITE + this.explodeTime + "s");

        this.explodeTime--;
        this.powerup--;
        if (this.explodeTime <= 0) {


            Location location = this.tagged.toBukkit().getLocation();
            location.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, location, 10);
            SoundUtil.send(location, Sound.ENTITY_GENERIC_EXPLODE, 1, 1);
            this.kill(this.tagged, "blew up!");

            this.tagTime = 10;
            ++this.cutoff;
            this.explodeTime = MAX_BARS / this.cutoff;
            this.explodeTimeMax = this.explodeTime;
        }
    }

    @Override
    public boolean playerDamage(PlayerData player, PlayerData attacker) {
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
    public boolean playerInteractAtBlock(PlayerData player, Block block) {
        if (block.getType() == Material.PLAYER_HEAD) {
            Skull skull = (Skull)block.getState();
            PlayerProfile offlinePlayer = skull.getOwnerProfile();
            if (offlinePlayer == null) return false;

            UUID uuid = skull.getOwningPlayer().getUniqueId();
            Powerup powerup = Powerup.getByUUID(uuid);
            if (powerup == null) return true;

            Player bukkitPlayer = player.toBukkit();
            bukkitPlayer.sendMessage(
                    Lang.get("TNTTag", "You have received the " + ChatColor.WHITE + powerup.getName() + ChatColor.GRAY + " power up."));
            bukkitPlayer.addPotionEffect(powerup.getEffect());
            SoundUtil.send(bukkitPlayer, Sound.ENTITY_PLAYER_LEVELUP, 2f, 1f);


            block.setType(Material.AIR);
            block.getState().update(true);
        }
        return false;
    }

    private void pickRandomTagger() {
        Random random = new Random();
        PlayerData randomPlayer = this.getAlive().get(random.nextInt(this.getAlive().size()));
        this.pickTagger(randomPlayer);
    }

    private void pickTagger(PlayerData data) {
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

    public PlayerData getTagged() {
        return tagged;
    }

    public int getTagTime() {
        return tagTime;
    }

    public int getExplodeTime() {
        return explodeTime;
    }
}
