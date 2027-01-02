package com.noah.mg.game.games.blockhunt;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameSettings;
import com.noah.mg.game.cooldown.CooldownManager;
import com.noah.mg.game.games.blockhunt.kits.JesterKit;
import com.noah.mg.game.games.blockhunt.kits.SprinterKit;
import com.noah.mg.game.kit.Kit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.game.payout.Payout;
import com.noah.mg.game.payout.PayoutItem;
import com.noah.mg.game.payout.PayoutType;
import com.noah.mg.listeners.PlayerGameListener;
import com.noah.mg.menu.MenuHolder;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemId;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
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

    private static final List<Long> RESTORE_BLOCK_DELAYS_TICKS = List.of(1L, 3L);

    public static final int TAUNT_COOLDOWN_SECONDS = 25;
    public static final int COINS_PER_FIND = 25;
    public static final int COINS_PER_TAUNT = 5;

    public static final ItemStack DISGUISE_ITEM = new ItemBuilder(Material.BOOKSHELF).name(ServerConstants.PRIMARY_COLOR + "Change Block").id(ItemId.BLOCK_HUNT_CHANGE_BLOCK).build();
    public static final ItemStack TAUNT_ITEM = new ItemBuilder(Material.NOTE_BLOCK).name(ServerConstants.PRIMARY_COLOR + "Taunt").id(ItemId.BLOCK_HUNT_TAUNT).build();

    private static final List<Sound> TAUNT_SOUNDS = List.of(
            Sound.ENTITY_CHICKEN_AMBIENT, Sound.ENTITY_VILLAGER_YES, Sound.ENTITY_CAT_AMBIENT, Sound.ENTITY_GOAT_SCREAMING_AMBIENT
    );

    private final Random random = new Random();
    private final Map<SlimePlayer, Disguise> disguises = new HashMap<>();
    private final Map<UUID, Long> lastCountedSwings = new HashMap<>();
    private final Map<UUID, Long> lastRightClicks = new HashMap<>();
    private final Map<UUID, Integer> findCounts = new HashMap<>();
    private final Map<UUID, Integer> tauntCounts = new HashMap<>();
    private CooldownManager cooldownManager;

    private BlockHuntRoles<SlimePlayer> roles = BlockHuntRoles.none();
    private int hidingSecondsLeft;

    public BlockHunt() {
        super(GameSettings.builder()
                .minPlayers(2)
                .maxPlayers(16)
                .lobbyDurationSeconds(60)
                .pregameDurationSeconds(ROLE_REVEAL_SECONDS)
                .gameDurationSeconds(HIDING_SECONDS + SEEKING_SECONDS)
                .build());
    }

    @Override
    public Class<BlockHuntMap> getMapClass() { return BlockHuntMap.class; }

    @Override
    public BlockHuntMap getMap() { return (BlockHuntMap) super.getMap(); }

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

        this.setGameScoreboard(new BlockHuntScoreboard(this));
        this.setKitManager(new KitManager(
                this,
                KitManager.DEFAULT_KIT,
                new SprinterKit(),
                new JesterKit()
        ));

        this.cooldownManager = new CooldownManager(this, 20, ChatColor.GREEN, ChatColor.WHITE);

        if (!Bukkit.getAllowFlight()) {
            LOGGER.warning("allow-flight is off in server.properties. Seekers who stand on a hider's block will be kicked for flying.");
        }
    }

    @Override
    public void start() {
        this.removeDisguises();
        this.lastCountedSwings.clear();
        this.lastRightClicks.clear();
        this.findCounts.clear();
        this.tauntCounts.clear();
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
            bukkitPlayer.getInventory().setItem(0, DISGUISE_ITEM);
            this.applyKit(hider);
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
        this.cooldownManager.update();
    }

    @Override
    public void stop() {
        // the lobby pays out after this, so the find and taunt counts stay until the next start
        this.removeDisguises();
        this.roles = BlockHuntRoles.none();
        this.cooldownManager.reset();
    }

    @Override
    public void leave(SlimePlayer player) {
        boolean wasSeeker = this.roles.isSeeker(player);
        this.removeDisguise(player);
        player.toBukkit().removePotionEffect(PotionEffectType.BLINDNESS);
        this.roles = this.roles.without(player);
        this.cooldownManager.remove(player);

        boolean isRoundRunning = this.getState() == State.PRE_STARTED || this.getState() == State.STARTED;
        boolean needsReplacement = wasSeeker && this.roles.seekers().isEmpty() && this.roles.hiders().size() >= 2;
        if (!isRoundRunning) return;
        if (!needsReplacement) {
            this.finishRoundIfDecided();
            return;
        }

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
    public boolean playerInteractAtBlock(SlimePlayer player, PlayerGameListener.ClickType type, Block block) {
        if (type == PlayerGameListener.ClickType.RIGHT) {
            this.lastRightClicks.put(player.getUUID(), System.currentTimeMillis());
            this.restoreSolidBlocksFor(player.toBukkit());
        }
        // a real crafting table would open and a hider would not, so neither may react to a click
        return this.getDisguiseMaterials().contains(block.getType());
    }

    @Override
    public void playerChangeHeldItem(SlimePlayer player) { this.hideHeldItemNextTick(player); }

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
    public boolean playerInteractWithItem(SlimePlayer player, PlayerGameListener.ClickType type, ItemStack itemStack) {
        // never cancels, or holding an item would stop players from opening doors
        if (!this.roles.isHider(player)) return false;

        ItemId id = ItemUtil.readId(itemStack);
        if (id == null) return false;

        if (id == ItemId.BLOCK_HUNT_CHANGE_BLOCK && this.isHidingPhase()) new DisguiseMenu(this, player);
        if (id == ItemId.BLOCK_HUNT_TAUNT && !this.isHidingPhase()) this.taunt(player);
        return false;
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

    @Override
    public List<SlimePlayer> winnersWhenTimeRunsOut() { return this.roles.winners(); }

    @Override
    public Payout getPayout(SlimePlayer player) {
        Payout payout = super.getPayout(player);
        int finds = this.findCounts.getOrDefault(player.getUUID(), 0);
        int taunts = this.tauntCounts.getOrDefault(player.getUUID(), 0);
        if (finds > 0) payout.add(new PayoutItem(PayoutType.COIN, finds * COINS_PER_FIND, "finding " + Lang.number(finds, "hider")));
        if (taunts > 0) payout.add(new PayoutItem(PayoutType.COIN, taunts * COINS_PER_TAUNT, Lang.number(taunts, "taunt")));
        return payout;
    }

    public boolean isHidingPhase() { return this.hidingSecondsLeft > 0; }
    public int getHidingSecondsLeft() { return this.hidingSecondsLeft; }
    public BlockHuntRoles<SlimePlayer> getRoles() { return this.roles; }

    public boolean isSolid(SlimePlayer player) {
        Disguise disguise = this.disguises.get(player);
        return disguise != null && disguise.isSolid();
    }

    public boolean canSolidifyHere(SlimePlayer player) {
        Disguise disguise = this.disguises.get(player);
        return disguise != null && disguise.canSolidifyHere();
    }

    public List<Material> getDisguiseMaterials() { return this.getMap().getDisguises(); }

    /** Only works while the seekers are held, even if a menu was left open. */
    public void changeDisguise(SlimePlayer player, Material material) {
        Disguise disguise = this.disguises.get(player);
        if (disguise == null || !this.isHidingPhase()) return;
        disguise.setMaterial(material);
        SoundUtil.send(player, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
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
            this.applyKit(seeker);
        }
        for (SlimePlayer hider : this.roles.hiders()) {
            Player bukkitPlayer = hider.toBukkit();
            boolean isChoosingBlock = bukkitPlayer.getOpenInventory().getTopInventory().getHolder() instanceof MenuHolder holder
                    && holder.getMenu() instanceof DisguiseMenu;
            if (isChoosingBlock) bukkitPlayer.closeInventory();
            bukkitPlayer.getInventory().setItem(0, TAUNT_ITEM);
            this.hideHeldItemNextTick(hider);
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
        this.findCounts.merge(seeker.getUUID(), 1, Integer::sum);

        Player bukkitSeeker = seeker.toBukkit();
        bukkitSeeker.setHealth(Math.min(SEEKER_MAX_HEALTH, bukkitSeeker.getHealth() + HEALTH_PER_FIND));
        SoundUtil.send(seeker, Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);

        this.turnIntoSeeker(hider);
    }

    private void turnIntoSeeker(SlimePlayer hider) {
        this.roles = this.roles.withHiderFound(hider);
        this.cooldownManager.remove(hider);
        this.prepareSeeker(hider);
        this.showRole(hider);
        this.finishRoundIfDecided();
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
        this.finishRoundIfDecided();
    }

    private void taunt(SlimePlayer hider) {
        if (this.cooldownManager.is(hider)) return; // the action bar already shows the time left

        Location blockCentre = this.disguises.get(hider).getBoundingBox().getCenter().toLocation(this.getMap().getWorld());
        World world = blockCentre.getWorld();
        world.playSound(blockCentre, RandomUtil.random(TAUNT_SOUNDS), 2f, 1f);
        world.spawnParticle(Particle.NOTE, blockCentre, 12, 0.6, 0.6, 0.6);

        this.tauntCounts.merge(hider.getUUID(), 1, Integer::sum);
        this.cooldownManager.add(hider, "Taunt", this.isJester(hider) ? JesterKit.TAUNT_COOLDOWN_SECONDS : TAUNT_COOLDOWN_SECONDS);
    }

    /** The server shows the real item to others at the end of this tick, so hide it after that. */
    private void hideHeldItemNextTick(SlimePlayer hider) {
        Bukkit.getScheduler().runTask(this.getPlugin(), () -> {
            Disguise disguise = this.disguises.get(hider);
            if (disguise != null) disguise.hideHeldItem();
        });
    }

    /**
     * The server answers a right-click with the real block, which would expose a solid hider. The
     * client may click once per hand, and the second click can arrive a tick after the first.
     */
    private void restoreSolidBlocksFor(Player viewer) {
        for (long delayTicks : RESTORE_BLOCK_DELAYS_TICKS) {
            Bukkit.getScheduler().runTaskLater(this.getPlugin(), () -> this.disguises.values().forEach(disguise -> disguise.showSolidBlockTo(viewer)), delayTicks);
        }
    }

    private void applyKit(SlimePlayer player) {
        Kit kit = this.getKitManager().get(player);
        if (kit != null) kit.apply(player);
    }

    private boolean isJester(SlimePlayer player) { return this.getKitManager().get(player) instanceof JesterKit; }

    private double getWrongHitDamage(SlimePlayer seeker) {
        if (this.isJester(seeker)) return JesterKit.WRONG_HIT_DAMAGE;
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

    /** Ends the round at once, so nothing in the next second can hand the win to the other side. */
    private void finishRoundIfDecided() {
        if (this.getState() == State.STARTED && this.roles.isDecided()) this.finishRound();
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
