package com.noah.mg.cosmetics.trail;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticAdapter;
import com.noah.mg.cosmetics.CosmeticType;
import org.bukkit.Material;

public class Trail implements Cosmetic {

    public static final Trail FLAME = new Trail(new FlameTrail(), Material.BLAZE_ROD, "Flame", "BURN BABY BURN", Rarity.UNCOMMON);

    private CosmeticAdapter adapter;
    private Material material;
    private String name;
    private String description;
    private Cosmetic.Rarity rarity;

    private Trail(CosmeticAdapter adapter, Material material, String name, String description, Cosmetic.Rarity rarity) {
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
        return "Trail";
    }

    @Override
    public Rarity getRarity() {
        return this.rarity;
    }

    @Override
    public CosmeticType getType() {
        return CosmeticType.TRAIL;
    }

    @Override
    public CosmeticAdapter getAdapter() {
        return this.adapter;
    }
}
