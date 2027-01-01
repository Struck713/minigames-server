package com.noah.mg.game.games.blockhunt;

import com.noah.mg.game.map.Map;
import org.bukkit.Material;

import java.util.List;
import java.util.Objects;

/** A map that can also list the blocks hiders may disguise themselves as. */
public class BlockHuntMap extends Map {

    /** Used by maps that do not list their own disguises. */
    public static final List<Material> DEFAULT_DISGUISES = List.of(
            Material.BOOKSHELF, Material.HAY_BLOCK, Material.BARREL, Material.CRAFTING_TABLE, Material.MELON,
            Material.PUMPKIN, Material.OAK_LOG, Material.OAK_PLANKS, Material.COBBLESTONE
    );

    private List<String> disguises;

    /** @return the blocks to hide as. Names that are not placeable blocks are left out. */
    public List<Material> getDisguises() {
        if (this.disguises == null) return DEFAULT_DISGUISES;

        List<Material> placeableBlocks = this.disguises.stream()
                .filter(Objects::nonNull)
                .map(Material::matchMaterial)
                .filter(Objects::nonNull)
                .filter(material -> material.isBlock() && material.isItem() && !material.isAir())
                .distinct()
                .toList();
        return placeableBlocks.isEmpty() ? DEFAULT_DISGUISES : placeableBlocks;
    }

}
