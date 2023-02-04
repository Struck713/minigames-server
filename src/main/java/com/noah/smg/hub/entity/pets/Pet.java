package com.noah.smg.hub.entity.pets;

import com.noah.smg.player.data.PlayerData;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.util.function.Consumer;

@Getter
public abstract class Pet {

    public enum Type {

        FROG(PetFrog.class, "Frog", "No, his name is not Marty.\n" + ChatColor.GRAY + "Marty is special.", Material.LILY_PAD),
        GOAT(PetGoat.class, "Goat", "BAAAAH.", Material.GOAT_HORN),
        BALLOON(PetBalloon.class, "Balloon", "You'll float too!", Material.CLAY_BALL),
        BABY_WITHER(PetBabyWither.class, "Baby Wither", "Don't ask us how we did it.", Material.WITHER_SKELETON_SKULL);

        private Class<? extends Pet> clazz;
        private String name;
        private String description;
        private Material material;

        Type(Class<? extends Pet> clazz, String name, String description, Material material) {
            this.clazz = clazz;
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

        public Pet newInstance() {
            try {
                return this.clazz.newInstance();
            } catch (InstantiationException | IllegalAccessException e) {
                System.out.println("Failed to create pet: " + this.clazz.getName());
                return null;
            }
        }

        public static void forEach(Consumer<Type> consumer) {
            for (Type type : values()) consumer.accept(type);
        }

    }

    @Setter private PlayerData owner;

    public abstract void spawn();
    public abstract void update();
    public abstract void destroy();

}
