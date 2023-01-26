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
import com.noah.smg.util.world.EntityUtil;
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

public class GamePortal extends Portal {

    private GameItems gameItem;
    private GameHandler gameHandler;
    private GameInventory gameInventory;
    private BukkitTask task;

    private LivingEntity entity;
    private ArmorStand header;
    private ArmorStand rightClick;
    private ArmorStand hopIn;
    private ArrayList<ValuedParticle> particles;

    public GamePortal(Hub plugin,
                      GameItems gameItem,
                      Location location,
                      GameHandler gameHandler,
                      GameInventory gameInventory) {
        super(plugin, location);
        this.gameItem = gameItem;
        this.gameHandler = gameHandler;
        this.gameInventory = gameInventory;
    }

    public void setActive(boolean active) {
        super.setActive(active);
        if (active) {
            this.header.setCustomName(ChatColor.YELLOW + ChatColor.BOLD.toString() + this.gameItem.getName());
            this.hopIn.setCustomName(ChatColor.GRAY + "Hop in to join a game");
            this.rightClick.setCustomName(ChatColor.GRAY + "Right-click to open server menu");
            return;
        }

        this.header.setCustomName(ChatColor.RED + ChatColor.BOLD.toString() + this.gameItem.getName());
        this.hopIn.setCustomName(ChatColor.GRAY + "This game is currently " + ChatColor.RED + "inactive" + ChatColor.GRAY + ".");
        this.rightClick.setCustomName(ChatColor.GRAY + "Want to play inactive games? Buy a " + ChatColor.LIGHT_PURPLE + ChatColor.BOLD + "BETA" + ChatColor.GRAY + " pass.");
    }

    @Override
    public void activate(PlayerData playerData) {
        gameHandler.join(playerData, this.gameItem.getName());
    }

    @Override
    public void spawn() {
        Location location = this.getLocation();
        World world = location.getWorld();
        Location stands = location.clone().add(0.0, 0.5, 0.0);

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

        this.entity = world.spawn(location, Skeleton.class);
        Skeleton skeleton = (Skeleton) this.entity;
        skeleton.setRemoveWhenFarAway(false);
        skeleton.setInvulnerable(true);
        skeleton.setLootTable(null);
        skeleton.setCollidable(false);
        skeleton.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(0);

        EntityEquipment entityEquipment = skeleton.getEquipment();
        entityEquipment.setItemInMainHand(this.gameItem.getItem(this.gameHandler));

        this.particles = new ArrayList<>();
        Particle effect = Particle.FIREWORKS_SPARK;
        final int radius = 1;
        for (int i = 0; i < 72; ++i) {
            double radians = Math.toRadians(i * 5);
            double x = Math.cos(radians) * radius;
            double z = Math.sin(radians) * radius;
            Location newLocation = this.getLocation().clone().add(x, 0.0, z);
            this.particles.add(new ValuedParticle(newLocation, effect, 25));
        }

        this.task = new BukkitRunnable() {

            int value = 0;

            public void run() {
                final ValuedParticle particle = particles.get(this.value);
                particle.play();
                ++this.value;
                if (this.value >= particles.size()) {
                    this.value = 0;
                }
            }
        }.runTaskTimer(this.getPlugin(), 0L, 1L);
    }

    @Override
    public void delete() {
        EntityUtil.kill(this.hopIn, this.rightClick, this.header, this.entity);
        this.task.cancel();
    }

    @Override
    public void onClick(PlayerData playerData) {
        Player player = playerData.toBukkit();
        GameItemInventory inventory = this.gameInventory.getGameItemInventory(this.gameItem);
        if (inventory == null) return;
        inventory.openInventory(player);
    }

    @Override
    public boolean isEntity(Entity entity) {
        return entity.equals(this.entity);
    }
}
