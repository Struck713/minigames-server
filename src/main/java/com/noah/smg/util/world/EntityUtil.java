package com.noah.smg.util.world;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

public class EntityUtil {

    public static void kill(LivingEntity... entities) {
        for (LivingEntity entity : entities) {
            entity.setHealth(0.0);
            entity.damage(100.0);
            entity.remove();
        }
    }

}
