package com.noah.smg.game.portal;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.util.EntityUtil;
import com.noah.smg.util.Lang;
import com.noah.smg.util.particle.ValuedParticle;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;

public class GamePortal implements Listener {
    private boolean active;
    private Location location;
    private String gameName;
    private GameHandler gameHandler;
    private PlayerManager playerManager;
    private BukkitTask task;
    private LivingEntity entity;
    private ArmorStand header;
    private ArmorStand rightClick;
    private ArmorStand hopIn;
    private ArrayList<ValuedParticle> particles;

    public GamePortal(final String gameName, final Location location, final GameHandler gameHandler, final PlayerManager playerManager) {
        this.active = true;
        this.location = location;
        this.gameName = gameName;
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        final ArrayList<GameLobby> lobbies = gameHandler.search(gameName);
        final World world = location.getWorld();
        final Location stands = location.clone().add(0.0, 0.5, 0.0);
        (this.header = (ArmorStand) world.spawn(stands, (Class) ArmorStand.class)).setVisible(false);
        this.header.setGravity(false);
        this.header.setCustomNameVisible(true);
        this.header.setCustomName(ChatColor.YELLOW + ChatColor.BOLD.toString() + gameName);
        (this.rightClick = (ArmorStand) world.spawn(stands.subtract(0.0, 0.21, 0.0), (Class) ArmorStand.class)).setVisible(false);
        this.rightClick.setGravity(false);
        this.rightClick.setCustomNameVisible(true);
        this.rightClick.setCustomName(ChatColor.GRAY + "Right-click to open server menu");
        (this.hopIn = (ArmorStand) world.spawn(stands.subtract(0.0, 0.21, 0.0), (Class) ArmorStand.class)).setVisible(false);
        this.hopIn.setGravity(false);
        this.hopIn.setCustomNameVisible(true);
        this.hopIn.setCustomName(ChatColor.GRAY + "Hop in to join a game");
        lobbies.clear();
        (this.entity = EntityUtil.spawnEntityWithNoAI(location, EntityType.VILLAGER)).setRemoveWhenFarAway(false);
        final ArrayList<LivingEntity> ent = gameHandler.getSpawnedEntities();
        ent.add((LivingEntity) this.hopIn);
        ent.add((LivingEntity) this.rightClick);
        ent.add((LivingEntity) this.header);
        ent.add(this.entity);
        this.particles = new ArrayList<ValuedParticle>();
    }

    public void loop(final Hub hub) {
        hub.registerEvents((Listener) this);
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
        }.runTaskTimer((Plugin) hub, 0L, 1L);
    }

    public void setActive(final boolean active) {
        this.active = active;
        if (active) {
            this.header.setCustomName(ChatColor.YELLOW + ChatColor.BOLD.toString() + this.gameName);
            this.hopIn.setCustomName(ChatColor.GRAY + "Hop in to join a game");
            this.rightClick.setCustomName(ChatColor.GRAY + "Right-click to open server menu");
            return;
        }
        this.header.setCustomName(ChatColor.RED + ChatColor.BOLD.toString() + this.gameName);
        this.hopIn.setCustomName(ChatColor.GRAY + "This game is currently " + ChatColor.RED + "inactive" + ChatColor.GRAY + ".");
        this.rightClick.setCustomName(ChatColor.GRAY + "Want to play inactive games? Buy a " + ChatColor.LIGHT_PURPLE + ChatColor.BOLD + "BETA" + ChatColor.GRAY + " pass.");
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
            final ConnectedPlayer connectedPlayer = this.playerManager.getByPlayer(player);
            this.gameHandler.join(connectedPlayer, this.gameName);
        }
    }
}
