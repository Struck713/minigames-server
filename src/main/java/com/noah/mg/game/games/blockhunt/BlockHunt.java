package com.noah.mg.game.games.blockhunt;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Random;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class BlockHunt extends Game {

    private static final Logger LOGGER = Logger.getLogger("BlockHunt");

    public static final String SEEKER_TAG = ChatColor.RED + "Seeker";
    public static final String HIDER_TAG = ChatColor.GREEN + "Hider";

    public static final int ROLE_REVEAL_SECONDS = 5;
    public static final int HIDING_SECONDS = 30;
    public static final int SEEKING_SECONDS = 300;

    public static final double SEEKER_REACH = 4.5;
    public static final double SEEKER_MAX_HEALTH = 20;
    public static final double WRONG_HIT_DAMAGE = 2;
    public static final double HEALTH_PER_FIND = 6;
    public static final long COUNTED_SWING_INTERVAL_MILLIS = 500;
    /** The client also swings when a right-click did something, such as opening a door. */
    public static final long RIGHT_CLICK_SWING_MILLIS = 150;

    /** Used by maps that do not list their own disguises. */
    public static final List<Material> DEFAULT_DISGUISES = List.of(
            Material.BOOKSHELF, Material.HAY_BLOCK, Material.BARREL, Material.CRAFTING_TABLE, Material.MELON,
            Material.PUMPKIN, Material.OAK_LOG, Material.OAK_PLANKS, Material.COBBLESTONE
    );

    private final Random random = new Random();
    private final Map<SlimePlayer, Disguise> disguises = new HashMap<>();
    private final Map<UUID, Long> lastCountedSwings = new HashMap<>();
    private final Map<UUID, Long> lastRightClicks = new HashMap<>();

    private BlockHuntRoles<SlimePlayer> roles = BlockHuntRoles.none();
    private int hidingSecondsLeft;

    @Override
    public void load() {
        this.setName("Block Hunt");
        this.setShortName("BH");
        this.setInformation(
                "Hide in plain sight as a block, or hunt down the blocks that don't belong!",
                HIDER_TAG + ChatColor.GRAY + " - " + ChatColor.WHITE + "Blend in, then stand still for 3 seconds to become a solid block.",
                SEEKER_TAG + ChatColor.GRAY + " - " + ChatColor.WHITE + "One hit finds a hider. Hitting a real block hurts you.",
                "Found hiders join the seekers."
        );

        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setPregameTime(ROLE_REVEAL_SECONDS);
        this.setGameTime(HIDING_SECONDS + SEEKING_SECONDS);
        this.setGameScoreboard(new BlockHuntScoreboard(this));

        if (!Bukkit.getAllowFlight()) {
            LOGGER.warning("allow-flight is off in server.properties. Seekers who stand on a hider's block will be kicked for flying.");
        }
    }

    @Override
    public void start() {
        this.removeDisguises();
        this.lastCountedSwings.clear();
        this.lastRightClicks.clear();
        this.hidingSecondsLeft = HIDING_SECONDS;
        this.roles = BlockHuntRoles.assign(this.getAlive(), this.random);

        World world = this.getMap().getWorld();
        // seekers only get health back by finding hiders
        world.setGameRule(GameRule.NATURAL_HEALTH_REGENERATION, false);

        List<MapPoint> spawnPoints = new ArrayList<>(this.getMap().getPoints());
        Collections.shuffle(spawnPoints, this.random);
        for (int i = 0; i < this.getAlive().size(); i++) {
            SlimePlayer player = this.getAlive().get(i);
            player.teleport(spawnPoints.get(i % spawnPoints.size()).toLocation(world));
            this.showRole(player);
        }
    }

    @Override
    public void preUpdate() {
        for (SlimePlayer hider : this.roles.hiders()) {
            Player bukkitPlayer = hider.toBukkit();
            this.disguises.put(hider, new Disguise(this.getPlugin(), bukkitPlayer, RandomUtil.random(this.getDisguiseMaterials())));
            // an empty slot, as others can see what an invisible player holds
            bukkitPlayer.getInventory().setHeldItemSlot(4);
        }
        this.roles.seekers().forEach(this::prepareSeeker);

        this.sendGameMessage("The seekers will be released in " + ChatColor.WHITE + HIDING_SECONDS + " seconds" + ChatColor.GRAY + ".");
    }

    @Override
    public void update() {
        // the lobby ends the game itself when time runs out, just before calling this
        if (this.getState() == State.ENDED || this.roles.isDecided()) {
            this.finishRound();
            return;
        }

        if (this.isHidingPhase()) {
            this.hidingSecondsLeft--;
            if (this.isHidingPhase()) this.sendGameActionBar(ChatColor.GRAY + "Seekers are released in " + ChatColor.WHITE + this.hidingSecondsLeft + ChatColor.GRAY + " seconds");
            else this.releaseSeekers();
        }

        this.disguises.values().forEach(disguise -> disguise.tick(this.isCellFree(disguise)));
    }

    @Override
    public void stop() {
        // the lobby pays out after this, so the find and taunt counts stay until the next start
        this.removeDisguises();
        this.roles = BlockHuntRoles.none();
    }

    @Override
    public void leave(SlimePlayer player) {
        boolean wasSeeker = this.roles.isSeeker(player);
        this.removeDisguise(player);
        player.toBukkit().removePotionEffect(PotionEffectType.BLINDNESS);
        this.roles = this.roles.without(player);

        boolean isRoundRunning = this.getState() == State.PRE_STARTED || this.getState() == State.STARTED;
        boolean needsReplacement = wasSeeker && this.roles.seekers().isEmpty() && this.roles.hiders().size() >= 2;
        if (!isRoundRunning || !needsReplacement) return;

        SlimePlayer replacement = RandomUtil.random(this.roles.hiders());
        this.roles = this.roles.withReplacementSeeker(replacement);
        this.sendGameMessage(ChatColor.WHITE + replacement.getName() + ChatColor.GRAY + " has taken over as the seeker.");
        this.showRole(replacement);
        // before the round has started, preUpdate prepares them along with everyone else
        if (this.getState() == State.STARTED) this.prepareSeeker(replacement);
    }

    @Override
    public boolean playerMove(SlimePlayer player, Location from, Location to) {
        boolean movedSideways = from.getX() != to.getX() || from.getZ() != to.getZ();
        if (this.roles.isSeeker(player)) return this.isHidingPhase() && movedSideways;

        Disguise disguise = this.disguises.get(player);
        if (disguise != null && (movedSideways || from.getY() != to.getY())) disguise.follow(to);
        return false;
    }

    @Override
    public void playerRightClick(SlimePlayer player) {
        this.lastRightClicks.put(player.getUUID(), System.currentTimeMillis());

        // the server answers a right-click with the real block, which would expose a solid hider
        Player bukkitPlayer = player.toBukkit();
        Bukkit.getScheduler().runTask(this.getPlugin(), () -> this.disguises.values().forEach(disguise -> disguise.showSolidBlockTo(bukkitPlayer)));
    }

    @Override
    public void playerSwing(SlimePlayer player) {
        if (!this.roles.isSeeker(player) || this.isHidingPhase()) return;
        if (isWithin(this.lastRightClicks, player, RIGHT_CLICK_SWING_MILLIS)) return;
        if (isWithin(this.lastCountedSwings, player, COUNTED_SWING_INTERVAL_MILLIS)) return;

        SeekerSwing<SlimePlayer> swing = this.traceSwing(player.toBukkit());
        if (swing.outcome() == SeekerSwing.Outcome.AIR) return;

        this.lastCountedSwings.put(player.getUUID(), System.currentTimeMillis());
        if (swing.outcome() == SeekerSwing.Outcome.HIDER) this.findHider(player, swing.foundHider());
        else this.punishWrongHit(player);
    }

    @Override
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker, double damage) { return true; }

    @Override
    public boolean playerDamage(SlimePlayer player, double damage) { return true; }

    /**
     * The listeners also call this for lethal falls, punches on a weak seeker and quitting.
     * None of those end a player's round here, so only a fall into the void counts.
     */
    @Override
    public void kill(SlimePlayer player, String reason) {
        if (!this.getAlive().contains(player)) return;
        if (player.toBukkit().getLocation().getY() > VOID_HEIGHT) return;

        if (this.roles.isHider(player)) {
            this.sendGameMessage(ChatColor.WHITE + player.getName() + ChatColor.GRAY + " " + reason);
            this.turnIntoSeeker(player);
            player.teleport(RandomUtil.random(this.getMap().getPoints()).toLocation(this.getMap().getWorld()));
            return;
        }
        this.eliminateSeeker(player, reason);
    }

    public boolean isHidingPhase() { return this.hidingSecondsLeft > 0; }
    public int getHidingSecondsLeft() { return this.hidingSecondsLeft; }
    public BlockHuntRoles<SlimePlayer> getRoles() { return this.roles; }

    public boolean isSolid(SlimePlayer player) {
        Disguise disguise = this.disguises.get(player);
        return disguise != null && disguise.isSolid();
    }

    public List<Material> getDisguiseMaterials() {
        List<Material> mapDisguises = this.getMap().getDisguises();
        return mapDisguises.isEmpty() ? DEFAULT_DISGUISES : mapDisguises;
    }

    private void showRole(SlimePlayer player) {
        boolean isSeeker = this.roles.isSeeker(player);
        String instruction = isSeeker ? "Find the blocks that are players." : "Blend in and don't get found.";
        TitleUtil.sendTitle(player.toBukkit(), isSeeker ? SEEKER_TAG : HIDER_TAG, ChatColor.GRAY + instruction, 1, 3, 1);
    }

    private void prepareSeeker(SlimePlayer player) {
        this.removeDisguise(player);

        Player bukkitPlayer = player.toBukkit();
        bukkitPlayer.getInventory().clear();
        bukkitPlayer.setHealth(SEEKER_MAX_HEALTH);
        if (this.isHidingPhase()) {
            bukkitPlayer.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, PotionEffect.INFINITE_DURATION, 0, false, false));
        }
    }

    private void releaseSeekers() {
        for (SlimePlayer seeker : this.roles.seekers()) {
            seeker.toBukkit().removePotionEffect(PotionEffectType.BLINDNESS);
        }
        this.sendGameMessage(ChatColor.WHITE + "The seekers have been released!");
        SoundUtil.sendAll(this.getPlayers(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1f);
    }

    private SeekerSwing<SlimePlayer> traceSwing(Player seeker) {
        Location eyeLocation = seeker.getEyeLocation();
        RayTraceResult blockHit = seeker.getWorld().rayTraceBlocks(eyeLocation, eyeLocation.getDirection(), SEEKER_REACH, FluidCollisionMode.NEVER, true);
        OptionalDouble nearestBlockDistance = blockHit == null
                ? OptionalDouble.empty()
                : OptionalDouble.of(blockHit.getHitPosition().distance(eyeLocation.toVector()));

        Map<SlimePlayer, BoundingBox> hiderBoxes = this.disguises.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().getBoundingBox()));
        return SeekerSwing.trace(eyeLocation.toVector(), eyeLocation.getDirection(), SEEKER_REACH, hiderBoxes, nearestBlockDistance);
    }

    private void findHider(SlimePlayer seeker, SlimePlayer hider) {
        this.sendGameMessage(ChatColor.WHITE + hider.getName() + ChatColor.GRAY + " was found by " + ChatColor.WHITE + seeker.getName() + ChatColor.GRAY + ".");

        Player bukkitSeeker = seeker.toBukkit();
        bukkitSeeker.setHealth(Math.min(SEEKER_MAX_HEALTH, bukkitSeeker.getHealth() + HEALTH_PER_FIND));
        SoundUtil.send(seeker, Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);

        this.turnIntoSeeker(hider);
    }

    private void turnIntoSeeker(SlimePlayer hider) {
        this.roles = this.roles.withHiderFound(hider);
        this.prepareSeeker(hider);
        this.showRole(hider);
    }

    private void punishWrongHit(SlimePlayer seeker) {
        Player bukkitPlayer = seeker.toBukkit();
        // damage() would go back through the damage listeners and be cancelled
        double healthLeft = bukkitPlayer.getHealth() - this.getWrongHitDamage(seeker);
        if (healthLeft <= 0) {
            this.eliminateSeeker(seeker, "hit one block too many.");
            return;
        }
        bukkitPlayer.setHealth(healthLeft);
        bukkitPlayer.sendHurtAnimation(0);
        SoundUtil.send(seeker, Sound.ENTITY_PLAYER_HURT, 1f, 1f);
    }

    private void eliminateSeeker(SlimePlayer seeker, String reason) {
        this.roles = this.roles.withSeekerEliminated(seeker);
        super.kill(seeker, reason);
    }

    private double getWrongHitDamage(SlimePlayer seeker) {
        return WRONG_HIT_DAMAGE;
    }

    /** Two hiders cannot be the same solid block, and nobody should end up stuck inside one. */
    private boolean isCellFree(Disguise disguise) {
        Block cell = disguise.getCell();
        boolean isTakenByHider = this.disguises.values().stream()
                .anyMatch(other -> other != disguise && other.getCell().equals(cell));
        boolean isTakenBySeeker = this.roles.seekers().stream()
                .anyMatch(seeker -> seeker.toBukkit().getBoundingBox().overlaps(BoundingBox.of(cell)));
        return !isTakenByHider && !isTakenBySeeker;
    }

    private void finishRound() {
        this.setWinners(this.roles.winners());
        this.removeDisguises();
        this.setState(State.ENDED);
    }

    private void removeDisguise(SlimePlayer player) {
        Disguise disguise = this.disguises.remove(player);
        if (disguise != null) disguise.remove();
    }

    private void removeDisguises() {
        this.disguises.values().forEach(Disguise::remove);
        this.disguises.clear();
    }

    private static boolean isWithin(Map<UUID, Long> times, SlimePlayer player, long millis) {
        return System.currentTimeMillis() - times.getOrDefault(player.getUUID(), 0L) < millis;
    }

}
