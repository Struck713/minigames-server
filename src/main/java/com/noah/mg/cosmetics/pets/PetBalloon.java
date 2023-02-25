package com.noah.mg.cosmetics.pets;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticAdapter;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemUtil;
import com.noah.mg.util.world.EntityUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class PetBalloon implements CosmeticAdapter {

    private double speed;

    private ArmorStand big;
    private ArmorStand little;

    public PetBalloon() {
        this.speed = 0.25;
    }

    @Override
    public void spawn(Cosmetic cosmetic, SlimePlayer player) {
        Location location = null;
        World world = location.getWorld();

        ItemStack helmet = new ItemStack(ItemUtil.randomWoolColor());
        this.big = world.spawn(location, ArmorStand.class);
        this.big.setGravity(false);
        this.big.setVisible(false);
        this.big.getEquipment().setHelmet(helmet);

        this.little = world.spawn(location.add(0, 0.55, 0), ArmorStand.class);
        this.little.setGravity(false);
        this.little.setVisible(false);
        this.little.setSmall(true);
        this.little.getEquipment().setHelmet(helmet);
    }

    @Override
    public void update(Cosmetic cosmetic, SlimePlayer player) {
//        Location location = this.getOwner().toBukkit()
//                .getLocation()
//                .add(0, 1, 0);

        Location location = null;
        Vector direction = location.getDirection().normalize();
        direction = new Vector(-direction.getZ(), 0, direction.getX()).normalize().multiply(1.15);

        // lerp
        Location petLocation = this.big.getLocation();
        Vector difference = location
                .add(direction)
                .subtract(petLocation)
                .toVector()
                .multiply(this.speed);

        petLocation.add(difference);
        this.big.teleport(petLocation);
        this.little.teleport(petLocation.add(0, 0.55, 0));
    }

    @Override
    public void destroy(Cosmetic cosmetic, SlimePlayer player) {
        EntityUtil.kill(this.big, this.little);
    }

}
