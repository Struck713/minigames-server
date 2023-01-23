package com.noah.smg.hub.world;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class VoidWorldGenerator extends ChunkGenerator {
    public boolean canSpawn(final World world, final int x, final int z) {
        return false;
    }

    public ChunkGenerator.ChunkData generateChunkData(final World world, final Random random, final int chunkX, final int chunkZ, final ChunkGenerator.BiomeGrid biome) {
        final ChunkGenerator.ChunkData data = Bukkit.createChunkData(world);
        for (int x = 0; x < 16; ++x) {
            for (int y = 0; y < 16; ++y) {
                for (int z = 0; z < 16; ++z) {
                    data.setBlock(x, y, z, Material.AIR);
                }
            }
        }
        return data;
    }

    public List<BlockPopulator> getDefaultPopulators(final World world) {
        return new ArrayList<BlockPopulator>();
    }
}
