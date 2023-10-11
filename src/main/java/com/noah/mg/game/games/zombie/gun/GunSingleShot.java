package com.noah.mg.game.games.zombie.gun;

import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.world.EntityUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Snowball;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class GunSingleShot extends Gun {

    public static final Gun INSTANCE = new GunSingleShot(5, 10);

    private GunSingleShot(int reload, int ammo) {
        super(reload, ammo);
    }

    @Override
    public void fire(ProjectileSource source, Location location) {
        Vector direction = location.getDirection();
        SoundUtil.send(location, Sound.ENTITY_FIREWORK_ROCKET_BLAST_FAR, .5f, 1f);
        Snowball snowball = EntityUtil.spawn(location, Snowball.class);
        snowball.setVelocity(direction.multiply(5));
        snowball.setShooter(source);
    }

    @Override
    public ItemStack getItem() {
        return new ItemBuilder(Material.IRON_HOE).amount(this.getReload()).name("Single Shot").build();
    }
}
