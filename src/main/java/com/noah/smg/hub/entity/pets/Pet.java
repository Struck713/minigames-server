package com.noah.smg.hub.entity.pets;

import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.util.function.Consumer;

public class Pet {

    public enum PetType {

        FROG("Frog", "No, his name is not Marty.\n" + ChatColor.GRAY + "Marty is special.", Material.LILY_PAD),
        GOAT("Goat", "BAAAAH.", Material.GOAT_HORN),
        BABY_WITHER("Baby Wither", "Don't ask us how we did it.", Material.WITHER_SKELETON_SKULL);

        private String name;
        private String description;
        private Material material;

        PetType(String name, String description, Material material) {
            this.name = name;
            this.description = description;
            this.material = material;
        }

        public String getName() {
            return this.name;
        }

        public String getDescription() {
            return this.description;
        }

        public Material getMaterial() {
            return this.material;
        }

        public static void forEach(Consumer<PetType> consumer) {
            for (PetType type : values()) consumer.accept(type);
        }

    }

    private PetType type;

}
