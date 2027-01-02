package com.noah.mg.util.world;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.entity.*;

public class EntityUtil {

    public static final float DISTANCE_BETWEEN_ARMOR_STANDS = 0.21f;

    public static void kill(LivingEntity... entities) {
        for (LivingEntity entity : entities) {
            entity.setHealth(0.0);
            entity.damage(100.0);
            entity.remove();
        }
    }

    public static void clearAll(World world) {
        world.getEntities().stream()
                .filter(entity -> entity instanceof LivingEntity)
                .map(entity -> (LivingEntity) entity)
                .filter(entity -> entity.getType() != EntityType.PLAYER)
                .forEach(EntityUtil::kill);
        EntityUtil.clearItems(world);
    }

    public static void clearItems(World world) {
        world.getEntitiesByClass(Item.class).forEach(Item::remove);
    }

    public static ArmorStand spawnStand(Location location, String name) {
        ArmorStand stand = EntityUtil.spawn(location, ArmorStand.class);
        stand.setVisible(false);
        stand.setGravity(false);
        stand.setCustomNameVisible(true);
        stand.setCustomName(name);
        return stand;
    }

    /** A firework in the server's colours, which explodes once it has flown as far as its power takes it. */
    public static Firework spawnFirework(Location location, int power, FireworkEffect.Type shape) {
        Firework firework = EntityUtil.spawn(location, Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();
        meta.setPower(power);
        meta.addEffect(FireworkEffect.builder()
                .withColor(Color.GREEN, Color.LIME, Color.WHITE, Color.GRAY)
                .with(shape)
                .withTrail()
                .withFlicker()
                .build()
        );
        firework.setFireworkMeta(meta);
        return firework;
    }

    public static <T extends Entity> T spawn(Location location, Class<T> clazz) {
        World world = location.getWorld();
        return world.spawn(location, clazz);
    }

}
