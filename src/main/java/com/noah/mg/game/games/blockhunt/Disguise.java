package com.noah.mg.game.games.blockhunt;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.BoundingBox;

import java.util.List;

/**
 * One hider's block. While they move it is a {@link BlockDisplay} gliding along with them. Once
 * they stand still it is a fake block on the grid, which everyone but the hider sees and the
 * server does not know about.
 */
public class Disguise {

    /** At this scale a player is 0.9 blocks tall, so they fit inside their own block. */
    public static final double HIDER_SCALE = 0.5;
    public static final long SOLIDIFY_AFTER_MILLIS = 3000;

    /**
     * The server only reports a move past 1/16 of a block, so a smaller leftover slide arrives with
     * the next head turn. Ignoring it keeps a solid hider solid while they look around.
     */
    private static final double IGNORED_MOVE_DISTANCE_SQUARED = 1 / 256D;

    private static final int DISPLAY_TELEPORT_TICKS = 2;
    private static final BlockData AIR = Material.AIR.createBlockData();

    private final Player hider;
    private final BlockDisplay display;
    private BlockData blockData;
    private Block solidBlock;
    private long stillSince;
    private Location stillLocation;
    private boolean canSolidifyHere = true;

    public Disguise(Plugin plugin, Player hider, Material material) {
        this.hider = hider;
        this.blockData = material.createBlockData();
        this.stillSince = System.currentTimeMillis();
        this.stillLocation = hider.getLocation();

        hider.getAttribute(Attribute.SCALE).setBaseValue(HIDER_SCALE);
        hider.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, PotionEffect.INFINITE_DURATION, 0, false, false, false));

        this.display = hider.getWorld().spawn(displayLocation(hider.getLocation()), BlockDisplay.class, spawned -> {
            spawned.setPersistent(false);
            spawned.setTeleportDuration(DISPLAY_TELEPORT_TICKS);
            spawned.setBlock(this.blockData);
            // hidden before it is first sent, so the hider's view never flashes
            hider.hideEntity(plugin, spawned);
        });
    }

    /** The hider moved, which undoes being solid. */
    public void follow(Location location) {
        if (this.stillLocation.distanceSquared(location) <= IGNORED_MOVE_DISTANCE_SQUARED) return;

        this.stillLocation = location.clone();
        this.stillSince = System.currentTimeMillis();
        this.unsolidify();
        this.display.teleport(displayLocation(location));
    }

    /**
     * Call every second.
     * @param cellIsFree whether nobody else is in the way of this hider becoming solid
     */
    public void tick(boolean cellIsFree) {
        this.hideHeldItem();

        if (this.isSolid()) {
            // viewers who just joined or reloaded the chunk have the real block
            this.viewers().forEach(this::showSolidBlockTo);
            return;
        }

        this.display.teleport(displayLocation(this.hider.getLocation()));
        this.canSolidifyHere = cellIsFree && this.getCell().getType().isAir();
        boolean stoodStill = System.currentTimeMillis() - this.stillSince >= SOLIDIFY_AFTER_MILLIS;
        if (stoodStill && this.canSolidifyHere) this.solidify();
    }

    public void solidify() {
        this.solidBlock = this.getCell();
        this.viewers().forEach(this::showSolidBlockTo);
        this.display.setBlock(AIR);
    }

    public void unsolidify() {
        if (!this.isSolid()) return;
        Block realBlock = this.solidBlock;
        this.solidBlock = null;

        this.display.teleport(displayLocation(this.hider.getLocation()));
        this.display.setBlock(this.blockData);
        this.viewers().forEach(viewer -> viewer.sendBlockChange(realBlock.getLocation(), realBlock.getBlockData()));
    }

    public void showSolidBlockTo(Player viewer) {
        if (!this.isSolid() || viewer.equals(this.hider)) return;
        viewer.sendBlockChange(this.solidBlock.getLocation(), this.blockData);
    }

    public void setMaterial(Material material) {
        this.blockData = material.createBlockData();
        if (this.isSolid()) this.viewers().forEach(this::showSolidBlockTo);
        else this.display.setBlock(this.blockData);
    }

    /** Turn the hider back into a normal player and leave nothing behind. */
    public void remove() {
        this.unsolidify();
        this.display.remove();
        this.hider.removePotionEffect(PotionEffectType.INVISIBILITY);
        this.hider.getAttribute(Attribute.SCALE).setBaseValue(1.0);
    }

    /** False on slabs, carpets, plants and the like, or when someone else is in the cell. */
    public boolean canSolidifyHere() { return this.canSolidifyHere; }

    public boolean isSolid() { return this.solidBlock != null; }

    /** The grid cell the hider is in, or would take up if they became solid. */
    public Block getCell() { return this.isSolid() ? this.solidBlock : this.hider.getLocation().getBlock(); }

    /** The block as seekers see it. */
    public BoundingBox getBoundingBox() {
        Location corner = this.isSolid() ? this.solidBlock.getLocation() : displayLocation(this.hider.getLocation());
        return BoundingBox.of(corner, corner.clone().add(1, 1, 1));
    }

    // an invisible player's held item is still drawn, and can poke out of the block
    public void hideHeldItem() {
        ItemStack nothing = new ItemStack(Material.AIR);
        this.viewers().forEach(viewer -> viewer.sendEquipmentChange(this.hider, EquipmentSlot.HAND, nothing));
    }

    private List<Player> viewers() {
        World world = this.display.getWorld();
        return world.getPlayers().stream().filter(player -> !player.equals(this.hider)).toList();
    }

    /** A display draws its block from its corner, so shift it to centre the block on the player. */
    private static Location displayLocation(Location playerLocation) {
        return new Location(playerLocation.getWorld(), playerLocation.getX() - 0.5, playerLocation.getY(), playerLocation.getZ() - 0.5);
    }

}
