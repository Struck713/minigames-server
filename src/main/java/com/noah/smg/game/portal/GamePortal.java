package com.noah.smg.game.portal;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.hub.GameInventory;
import com.noah.smg.hub.GameItemInventory;
import com.noah.smg.hub.GameItems;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.particle.ValuedParticle;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class GamePortal implements Listener {

    private boolean active;
    private Location location;
    private GameItems gameItem;
    private GameHandler gameHandler;
    private PlayerDataManager playerManager;
    private GameInventory gameInventory;

    private BukkitTask task;
    private LivingEntity entity;
    private ArmorStand header;
    private ArmorStand rightClick;
    private ArmorStand hopIn;
    private ArrayList<ValuedParticle> particles;

    public GamePortal(GameItems gameItem,
                      Location location,
                      GameHandler gameHandler,
                      PlayerDataManager playerManager,
                      GameInventory gameInventory) {
        this.active = true;
        this.gameItem = gameItem;
        this.location = location;
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.gameInventory = gameInventory;

        final List<GameLobby> lobbies = gameHandler.search(gameItem.getName());
        final World world = location.getWorld();
        final Location stands = location.clone().add(0.0, 0.5, 0.0);

        this.header = world.spawn(stands, ArmorStand.class);
        this.header.setVisible(false);
        this.header.setGravity(false);
        this.header.setCustomNameVisible(true);
        this.header.setCustomName(ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + gameItem.getName());

        this.rightClick = world.spawn(stands.subtract(0.0, 0.21, 0.0), ArmorStand.class);
        this.rightClick.setVisible(false);
        this.rightClick.setGravity(false);
        this.rightClick.setCustomNameVisible(true);
        this.rightClick.setCustomName(ChatColor.GRAY + "Right-click to open server menu");

        this.hopIn = world.spawn(stands.subtract(0.0, 0.21, 0.0), ArmorStand.class);
        this.hopIn.setVisible(false);
        this.hopIn.setGravity(false);
        this.hopIn.setCustomNameVisible(true);
        this.hopIn.setCustomName(ChatColor.GRAY + "Hop in to join a game");

        lobbies.clear();

        this.entity = world.spawn(location, Skeleton.class);
        Skeleton skeleton = (Skeleton) this.entity;
        skeleton.setRemoveWhenFarAway(false);
        skeleton.setInvulnerable(true);
        skeleton.setLootTable(null);
        skeleton.setCollidable(false);
        skeleton.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(0);

        EntityEquipment entityEquipment = skeleton.getEquipment();
        entityEquipment.setItemInMainHand(this.gameItem.getItem(this.gameHandler));

        final ArrayList<LivingEntity> ent = gameHandler.getSpawnedEntities();
        ent.add(this.hopIn);
        ent.add(this.rightClick);
        ent.add(this.header);
        ent.add(this.entity);

        this.particles = new ArrayList<>();
    }

    public void loop(final Hub hub) {
        hub.registerEvents(this);
        final Particle effect = Particle.FIREWORKS_SPARK;
        final int radius = 1;
        for (int i = 0; i < 72; ++i) {
            final double radians = Math.toRadians(i * 5);
            final double x = Math.cos(radians) * radius;
            final double z = Math.sin(radians) * radius;
            final Location newLocation = this.location.clone().add(x, 0.0, z);
            this.particles.add(new ValuedParticle(newLocation, effect, 25));
        }
        this.task = new BukkitRunnable() {
            int value = 0;

            public void run() {
                final ValuedParticle particle = GamePortal.this.particles.get(this.value);
                particle.play();
                ++this.value;
                if (this.value >= GamePortal.this.particles.size()) {
                    this.value = 0;
                }
            }
        }.runTaskTimer(hub, 0L, 1L);
    }

    public GamePortal setActive(final boolean active) {
        this.active = active;
        if (active) {
            this.header.setCustomName(ChatColor.YELLOW + ChatColor.BOLD.toString() + this.gameItem.getName());
            this.hopIn.setCustomName(ChatColor.GRAY + "Hop in to join a game");
            this.rightClick.setCustomName(ChatColor.GRAY + "Right-click to open server menu");
            return this;
        }

        this.header.setCustomName(ChatColor.RED + ChatColor.BOLD.toString() + this.gameItem.getName());
        this.hopIn.setCustomName(ChatColor.GRAY + "This game is currently " + ChatColor.RED + "inactive" + ChatColor.GRAY + ".");
        this.rightClick.setCustomName(ChatColor.GRAY + "Want to play inactive games? Buy a " + ChatColor.LIGHT_PURPLE + ChatColor.BOLD + "BETA" + ChatColor.GRAY + " pass.");
        return this;
    }

    @EventHandler
    public void onMove(final PlayerMoveEvent event) {
        final Player player = event.getPlayer();
        final Location location = player.getLocation();
        if (this.location.getWorld() != location.getWorld()) {
            return;
        }
        if (this.location.distance(location) < 1.0) {
            if (!this.active) {
                player.sendMessage(Lang.get("Game", ChatColor.GRAY + "This game is currently " + ChatColor.RED + "inactive" + ChatColor.GRAY + "."));
                return;
            }
            final PlayerData connectedPlayer = this.playerManager.getByPlayer(player);
            this.gameHandler.join(connectedPlayer, this.gameItem.getName());
        }
    }

    @EventHandler
    public void onClick(PlayerInteractEntityEvent event) {
        Entity entity = event.getRightClicked();
        if (!(entity instanceof LivingEntity)) return;
        LivingEntity livingEntity = (LivingEntity) entity;
        if (!livingEntity.equals(this.entity)) return;

        Player player = event.getPlayer();
        GameItemInventory inventory = this.gameInventory.getGameItemInventory(this.gameItem);
        if (inventory == null) return;
        inventory.openInventory(player);
    }

    @EventHandler
    public void onBurn(EntityCombustEvent event) {
        Entity entity = event.getEntity();
        if (!this.entity.equals(entity)) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onTarget(EntityTargetEvent event) {
        Entity entity = event.getEntity();
        if (!this.entity.equals(entity)) return;
        EntityTargetEvent.TargetReason reason = event.getReason();
        if (reason != EntityTargetEvent.TargetReason.CLOSEST_PLAYER) return;
        event.setCancelled(true);
    }

    public void onDie(EntityDeathEvent event) {
        Entity entity = event.getEntity();
        if (!this.entity.equals(entity)) return;
        event.getDrops().clear();
    }

}
