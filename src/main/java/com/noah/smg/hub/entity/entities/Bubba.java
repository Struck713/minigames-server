package com.noah.smg.hub.entity.entities;

import com.noah.smg.Hub;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.hub.RewardsInventory;
import com.noah.smg.hub.entity.Interactable;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.world.EntityUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Slime;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public class Bubba implements Interactable {

    private Hub plugin;
    private StatisticsManager statisticsManager;
    private Location location;

    private Slime slime;

    private ArmorStand name;
    private ArmorStand info;

    public Bubba(Hub plugin, StatisticsManager statisticsManager, World world) {
        this.plugin = plugin;
        this.statisticsManager = statisticsManager;
        this.location = new Location(world, 76.5, 67, -2.5, 45f, 0f);
    }

    @Override
    public void spawn() {
        World world = this.location.getWorld();
        this.slime = world.spawn(location, Slime.class);
        this.slime.setCollidable(false);
        this.slime.setSize(2);
        this.slime.setRemoveWhenFarAway(false);
        this.slime.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(0);

        EntityEquipment entityEquipment = this.slime.getEquipment();
        entityEquipment.setItemInMainHand(new ItemStack(Material.DIRT));

        this.name = EntityUtil.spawnStand(this.location, ServerConstants.PRIMARY_COLOR + "Bubba The Slime");
        this.info = EntityUtil.spawnStand(this.location.clone().subtract(0, EntityUtil.DISTANCE_BETWEEN_ARMOR_STANDS, 0), ChatColor.GRAY + "Click to claim your rewards!");
    }

    @Override
    public void onClick(PlayerData playerData) {
        new RewardsInventory(this.plugin, playerData, this.statisticsManager);
    }

    @Override
    public void destroy() {
        EntityUtil.kill(this.slime, this.name, this.info);
    }

    @Override
    public boolean isEntity(Entity entity) {
        return this.slime.equals(entity);
    }
}
