package com.noah.mg.cosmetics.pets;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticAdapter;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemUtil;
import com.noah.mg.util.world.EntityUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;

public class PetBalloon implements CosmeticAdapter {

    private ArmorStand big;
    private ArmorStand little;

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
    public void destroy(Cosmetic cosmetic, SlimePlayer player) {
        EntityUtil.kill(this.big, this.little);
    }

}
