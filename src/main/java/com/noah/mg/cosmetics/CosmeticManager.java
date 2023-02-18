package com.noah.mg.cosmetics;

import com.noah.mg.cosmetics.hat.Hat;
import com.noah.mg.cosmetics.pets.*;
import com.noah.mg.cosmetics.trail.Trail;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CosmeticManager {

    private final Logger LOGGER = Logger.getLogger("Cosmetics");
    private List<Cosmetic> cosmetics;

    public CosmeticManager() {
        this.cosmetics = new ArrayList<>();

        LOGGER.info("Registering cosmetics...");
        this.registerAll(Hat.class);
        this.registerAll(Pet.class);
        this.registerAll(Trail.class);
        LOGGER.info("Registered " +  cosmetics.size() + " cosmetics.");

    }

    public <T extends Cosmetic> void registerAll(Class<T> clazz) {
        for (Field f : clazz.getFields()) {
            try {
                T cosmetic = (T) f.get(clazz);
                this.register(cosmetic);
            } catch (IllegalAccessException e) {
                LOGGER.info("Failed to register " + f + " from " + clazz.getName());
            }
        }
    }

    public void register(Cosmetic cosmetic) {
        this.cosmetics.add(cosmetic);
        LOGGER.info("| Registered cosmetic: " + cosmetic.getName());
    }

    public <T extends Cosmetic> List<T> ofClass(Class<T> x) {
        return this.cosmetics.stream()
                .filter(cosmetic -> {
                    Class<? extends Cosmetic> clazz = cosmetic.getClass();
                    return clazz.isAssignableFrom(x);
                })
                .map(cosmetic -> (T)cosmetic)
                .collect(Collectors.toList());
    }

}
