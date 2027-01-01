package com.noah.mg.cosmetics.pets;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticAdapter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Pet implements Cosmetic {

    public static final Pet BABY_WITHER = new Pet(new PetBabyWither(), Material.WITHER_SKELETON_SKULL, "Baby Wither", "Don't ask us how we did it.", Rarity.LEGENDARY);
    public static final Pet BALLOON = new Pet(new PetBalloon(), Material.CLAY_BALL, "Balloon", "You'll float too!", Rarity.RARE);
    public static final Pet GOAT = new Pet(new PetGoat(), Material.GOAT_HORN, "Goat", "BAAAAH.", Rarity.UNCOMMON);
    public static final Pet FROG = new Pet(new PetFrog(), Material.LILY_PAD, "Frog", "No, his name is not Marty. Marty is special.", Cosmetic.Rarity.EPIC);

    private final CosmeticAdapter adapter;
    private final Material material;
    private final String name;
    private final String description;
    private final Cosmetic.Rarity rarity;

    @Override
    public String getCategory() {
        return "Pet";
    }

    @Override
    public Type getType() {
        return Type.PET;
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
