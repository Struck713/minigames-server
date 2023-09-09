package com.noah.mg.util.world;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;

import com.noah.mg.util.player.SoundUtil;

public class BlockUtil {

    public static List<Block> generateSphere(Block center, int radius, boolean hollow) {

        List<Block> circleBlocks = new ArrayList<>();

        Location centerBlock = center.getLocation();
        World world = centerBlock.getWorld();
        int bx = centerBlock.getBlockX();
        int by = centerBlock.getBlockY();
        int bz = centerBlock.getBlockZ();

        for(int x = bx - radius; x <= bx + radius; x++) {
            for(int y = by - radius; y <= by + radius; y++) {
                for(int z = bz - radius; z <= bz + radius; z++) {
                    double distance = ((bx-x) * (bx-x) + ((bz-z) * (bz-z)) + ((by-y) * (by-y)));
                    if(distance < radius * radius && !(hollow && distance < ((radius - 1) * (radius - 1)))) {
                        Block block = world.getBlockAt(x, y, z);
                        if (block.getType() == Material.AIR) continue;
                        circleBlocks.add(block);
                    }
                }
            }
        }

        return circleBlocks;
    }

    public static List<Block> getSurroundingBlocks(Location location, int radius) {
        List<Block> blocks = new ArrayList<>();
        World world = location.getWorld();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= 0; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Block targetBlock = world.getBlockAt(location.clone().add(x, y, z));
                    if (targetBlock == null || targetBlock.getType() == Material.AIR) continue;
                    blocks.add(targetBlock);
                }
            }
        }
        return blocks;
    }

    public static void setBlock(Location location, Material material, boolean doEffects) {
        BlockUtil.setBlock(location.getBlock(), material, doEffects);
    }

    public static void setBlock(Block block, Material material, boolean doEffects) {
        if (doEffects) {
            Location location = block.getLocation();
            SoundUtil.send(location, block.getBlockData().getSoundGroup().getBreakSound());
            block.getWorld().spawnParticle(Particle.BLOCK_DUST, location, 10, block.getBlockData());
        }
        block.setType(material);
        block.getState().update();
    }

    public static boolean equals(Location a, Location b) {
        return a.getWorld().equals(b.getWorld())
                && a.getX() == b.getX()
                && a.getY() == b.getY()
                && a.getZ() == b.getZ();
    }

}
