package com.noah.mg.hub.world;

import org.bukkit.World;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;

import java.util.ArrayList;
import java.util.List;

/** Leaves every chunk empty: a ChunkGenerator generates no terrain unless told to. */
public class VoidWorldGenerator extends ChunkGenerator {
    @Override
    public boolean canSpawn(final World world, final int x, final int z) {
        return false;
    }

    @Override
    public List<BlockPopulator> getDefaultPopulators(final World world) {
        return new ArrayList<BlockPopulator>();
    }
}
