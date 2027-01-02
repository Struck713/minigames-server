package com.noah.mg.game.mode.zombiesurvival;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;

@AllArgsConstructor
@Getter
public abstract class Gun {

    private int reload;
    private int ammo;

    public abstract void fire(ProjectileSource source, Location location);
    public abstract ItemStack getItem();

}
