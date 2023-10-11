package com.noah.mg.game.games.zombie.gun;

import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.world.EntityUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Snowball;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class GunMultishot extends Gun {

    public static final Gun INSTANCE = new GunMultishot(5, 10);

    private GunMultishot(int reload, int ammo) {
        super(reload, ammo);
    }

    @Override
    public void fire(ProjectileSource source, Location location) {
        Vector direction = location.getDirection();
        SoundUtil.send(location, Sound.ENTITY_FIREWORK_ROCKET_BLAST_FAR, .5f, 1f);
        for (double i = 0; i < 1; i += 0.5) {
//            Snowball snowball = EntityUtil.spawn(location.clone().add(0, i, 0), Snowball.class);
//            snowball.setVelocity(direction.normalize().multiply(2));

            double x = direction.getX() / 6.0;
            double z = direction.getZ() / 6.0;
            Snowball snowball = EntityUtil.spawn(location.clone().add(-z, i, x), Snowball.class);
            snowball.setVelocity(direction.normalize().multiply(2));
            snowball.setShooter(source);

            snowball = EntityUtil.spawn(location.clone().add(z, i, -x), Snowball.class);
            snowball.setVelocity(direction.normalize().multiply(2));
            snowball.setShooter(source);
        }
    }

    @Override
    public ItemStack getItem() {
        return new ItemBuilder(Material.IRON_SHOVEL).amount(this.getReload()).name("Multishot").build();
    }
}
