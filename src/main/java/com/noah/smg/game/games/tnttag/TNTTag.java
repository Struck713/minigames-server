package com.noah.smg.game.games.tnttag;

import com.noah.smg.game.Game;
import com.noah.smg.game.games.tnttag.kit.DefaultKit;
import com.noah.smg.game.games.tnttag.kit.JumperKit;
import com.noah.smg.game.games.tnttag.kit.SpeedDemonKit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.RandomUtil;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.player.SoundUtil;
import com.noah.smg.util.world.Cuboid;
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

import java.util.Arrays;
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

    private PlayerManager playerManager;
    private PlayerData tagged;
    private int tagTime;
    private int cutoff;
    private int explodeTime;
    private int explodeTimeMax;
    private int powerup;

    public TNTTag(PlayerManager playerManager) {
        this.playerManager = playerManager;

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
    public void load() {
    }

    private Cuboid region;

    @Override
    public void start() {

        Map map = this.getSelectedMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = map.getData().getPoints();
        MapPoint a = filePoints.get(0);
        MapPoint b = filePoints.get(1);

        this.region = new Cuboid(a.toLocation(world), b.toLocation(world));

        for (PlayerData player : this.getAlive()) {
            Location location = this.region.getRandom();
            player.toBukkit().teleport(location);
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
            Location rand = this.region.getRandom();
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

        final String timeLeft = StringUtils.repeat("|", this.explodeTime / this.cutoff);
        final String overall = StringUtils.repeat("|", this.explodeTimeMax - this.explodeTime / this.cutoff);
        this.sendGameActionBar(ChatColor.RED + timeLeft + ChatColor.WHITE + overall);
        this.explodeTime--;
        this.powerup--;
        if (this.explodeTime <= 0) {
            this.kill(this.tagged, "blew up!");

            Location location = this.tagged.toBukkit().getLocation();
            location.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, location, 10);
            SoundUtil.send(location, Sound.ENTITY_GENERIC_EXPLODE, 1, 1);

            this.tagTime = 10;
            ++this.cutoff;
            this.explodeTime = 60 / this.cutoff;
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
            OfflinePlayer offlinePlayer = skull.getOwningPlayer();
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
        return true;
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
