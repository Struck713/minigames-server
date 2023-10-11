package com.noah.mg.game.games.zombie.gun;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

@AllArgsConstructor
@Getter
public abstract class Gun {

    private int reload;
    private int ammo;

    public abstract void fire(ProjectileSource source, Location location);
    public abstract ItemStack getItem();

}
