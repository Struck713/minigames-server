package com.noah.mg.util.world;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.*;

import java.util.function.Predicate;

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

    public static <T extends LivingEntity> void clear(World world, Class<T> type, Predicate<T> qualifier) {
        world.getEntities().stream()
                .filter(entity -> entity instanceof LivingEntity)
                .map(entity -> (LivingEntity) entity)
                .filter(entity -> entity.getClass().isAssignableFrom(type))
                .map(entity -> (T)entity)
                .filter(qualifier)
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

    public static <T extends Entity> T spawn(Location location, Class<T> clazz) {
        World world = location.getWorld();
        return world.spawn(location, clazz);
    }

}
