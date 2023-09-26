package com.noah.mg.game.games.zombie.objects;

import com.noah.mg.util.world.BlockUtil;
import com.noah.mg.util.world.EntityUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class RewardChest extends BukkitRunnable {

    private Location location;
    private ItemStack display;

    private ArmorStand itemDisplay;
    private int state = 0;

    public RewardChest(Location location, ItemStack display) {
        this.location = new Location(location.getWorld(), location.getBlockX() + 0.5, location.getBlockY(), location.getBlockZ() + 0.5);
        this.display = display;
    }

    public void spawn() {
        Block block = this.location.getBlock();
        BlockUtil.setBlock(block, Material.CHEST, false);
        Chest chest = (Chest) block.getState();
        chest.open();

        this.itemDisplay = EntityUtil.spawnStand(this.location.clone().subtract(0, 1, 0), "");
        this.itemDisplay.setCustomNameVisible(false);
        this.itemDisplay.getEquipment().setHelmet(this.display);
    }

    @Override
    public void run() {
        Location current = this.itemDisplay.getLocation();
        if (this.state < 15) {
            current.add(0, 0.01, 0);
            this.state++;
        }

        current.setYaw((current.getYaw() + 5f) % 360f);
        System.out.println(current.getYaw());

        this.itemDisplay.teleport(current);
    }

}
