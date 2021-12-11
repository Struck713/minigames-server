package com.noah.smg.util.world;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

public class EntityUtil {

    public static LivingEntity spawnEntityWithNoAI(Location location, EntityType type) {
        final LivingEntity entity = (LivingEntity) location.getWorld().spawnEntity(location, type);
        entity.setAI(false);
        return entity;
    }

}
