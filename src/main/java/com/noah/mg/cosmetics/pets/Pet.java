package com.noah.mg.cosmetics.pets;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticAdapter;
import com.noah.mg.cosmetics.CosmeticType;
import org.bukkit.Material;
import org.bukkit.profile.PlayerProfile;

import java.lang.reflect.InvocationTargetException;

public class Pet implements Cosmetic {

    public static final Pet BABY_WITHER = new Pet(new PetBabyWither(), Material.WITHER_SKELETON_SKULL, "Baby Wither", "Don't ask us how we did it.", Rarity.LEGENDARY);
    public static final Pet BALLOON = new Pet(new PetBalloon(), Material.CLAY_BALL, "Balloon", "You'll float too!", Rarity.RARE);
    public static final Pet GOAT = new Pet(new PetGoat(), Material.GOAT_HORN, "Goat", "BAAAAH.", Rarity.UNCOMMON);
    public static final Pet FROG = new Pet(new PetFrog(), Material.LILY_PAD, "Frog", "No, his name is not Marty. Marty is special.", Cosmetic.Rarity.EPIC);

    private Material material;
    private String name;
    private String description;
    private Cosmetic.Rarity rarity;
    private CosmeticAdapter adapter;

    private Pet(CosmeticAdapter adapter, Material material, String name, String description, Cosmetic.Rarity rarity) {
        this.adapter = adapter;
        this.material = material;
        this.name = name;
        this.description = description;
        this.rarity = rarity;
    }

    @Override
    public Material getMaterial() {
        return this.material;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @Override
    public String getCategory() {
        return "Pet";
    }

    @Override
    public Rarity getRarity() {
        return this.rarity;
    }

    @Override
    public CosmeticType getType() {
        return CosmeticType.PET;
    }

    @Override
    public CosmeticAdapter getAdapter() {
        return this.adapter;
    }

    //    @Override
//    public CosmeticAdapter getAdapter() {
//        try {
//            return this.adapter.getDeclaredConstructor().newInstance();
//        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
//            System.out.println("Failed to initialize new class: " + this.adapter.getName());
//        }
//        return null;
//    }
}
