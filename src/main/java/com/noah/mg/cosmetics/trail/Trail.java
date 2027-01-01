package com.noah.mg.cosmetics.trail;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticAdapter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Trail implements Cosmetic {

    public static final Trail FLAME = new Trail(new FlameTrail(), Material.BLAZE_ROD, "Flame", "BURN BABY BURN", Rarity.UNCOMMON);

    private final CosmeticAdapter adapter;
    private final Material material;
    private final String name;
    private final String description;
    private final Cosmetic.Rarity rarity;

    @Override
    public String getCategory() {
        return "Trail";
    }

    @Override
    public Type getType() {
        return Type.TRAIL;
    }
}
