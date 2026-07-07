package com.noah.mg.hub.entity.entities;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Slime;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.SlimeSplitEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.hub.entity.Interactable;
import com.noah.mg.listeners.events.PlayerDataEvent;
import com.noah.mg.menu.menus.RewardsMenu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.StatisticsManager;
import com.noah.mg.util.world.EntityUtil;
import com.noah.mg.util.world.UpdatedArmorStand;

public class Bubba implements Interactable, Listener {

    private Hub plugin;
    private StatisticsManager statisticsManager;
    private Location location;

    private Slime slime;

    private ArmorStand name;
    private UpdatedArmorStand playerName;
    private ArmorStand info;

    public Bubba(Hub plugin, StatisticsManager statisticsManager, World world) {
        this.plugin = plugin;
        this.statisticsManager = statisticsManager;
        this.location = new Location(world, 76.5, 67, -2.5, 45f, 0f);

        this.plugin.registerEvents(this);
    }

    @Override
    public void spawn() {
        World world = this.location.getWorld();
        this.slime = world.spawn(location, Slime.class);
        this.slime.setCollidable(false);
        this.slime.setSize(2);
        this.slime.setRemoveWhenFarAway(false);
        this.slime.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0);

        EntityEquipment entityEquipment = this.slime.getEquipment();
        entityEquipment.setItemInMainHand(new ItemStack(Material.DIRT));

        this.name = EntityUtil.spawnStand(this.location, ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + "Bubba The Slime");
        this.playerName = new UpdatedArmorStand(
                this.location.subtract(0, EntityUtil.DISTANCE_BETWEEN_ARMOR_STANDS, 0),
                ChatColor.GRAY + "Hey, you!",
                player -> ChatColor.GRAY + "Hey, " + ChatColor.WHITE + player.getName() + ChatColor.GRAY + "!"
        );
        this.info = EntityUtil.spawnStand(this.location.subtract(0, EntityUtil.DISTANCE_BETWEEN_ARMOR_STANDS, 0), ChatColor.GRAY + "I have some awards for you!");
    }

    @Override
    public void onClick(SlimePlayer playerData) {
        this.playerName.update(playerData);
        new RewardsMenu(playerData, this.statisticsManager);
    }

    @Override
    public void destroy() {
        this.playerName.destroy();
        EntityUtil.kill(this.slime, this.name, this.info);
    }

    @Override
    public boolean isEntity(Entity entity) {
        return this.slime.getUniqueId().equals(entity.getUniqueId());
    }

    @EventHandler
    public void onJoin(PlayerDataEvent event) {
        if (event.getStatus() != PlayerDataEvent.Status.JOIN_SERVER) return;
        new BukkitRunnable() {

            @Override
            public void run() {
                playerName.update(event.getPlayerData());
            }

        }.runTaskLater(this.plugin, 2l);
    }

    @EventHandler
    public void onSplit(SlimeSplitEvent event) {
        if (!isEntity(event.getEntity())) return;
        event.setCancelled(true);
    }

}
