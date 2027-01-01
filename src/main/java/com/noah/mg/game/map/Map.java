package com.noah.mg.game.map;

import com.noah.mg.ServerConstants;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Map {

    @Getter @Setter
    private transient MapInformation information;
    @Getter @Setter(AccessLevel.PACKAGE)
    private transient World world;

    private java.util.Map<String, List<MapPoint>> points;
    private List<String> disguises;

    public Map() {}

    public void unload() {
        if (!isLoaded()) return;

        World world = this.getWorld();
        for (Player player : world.getPlayers()) player.teleport(ServerConstants.getSpawnLocation());

        Bukkit.unloadWorld(world, true);

        try {
            FileUtils.deleteDirectory(world.getWorldFolder());
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.world = null;
    }

    public List<MapPoint> getPoints() { return this.getPoints("spawns"); }
    public List<MapPoint> getPoints(String key) { return this.points.get(key); }

    /**
     * @return the blocks players can disguise themselves as, or an empty list if the map names none.
     *         Names that are not placeable blocks are left out.
     */
    public List<Material> getDisguises() {
        if (this.disguises == null) return Collections.emptyList();
        return this.disguises.stream()
                .filter(Objects::nonNull)
                .map(Material::matchMaterial)
                .filter(Objects::nonNull)
                .filter(material -> material.isBlock() && material.isItem() && !material.isAir())
                .distinct()
                .toList();
    }

    public boolean isLoaded() { return this.world != null; }

}
