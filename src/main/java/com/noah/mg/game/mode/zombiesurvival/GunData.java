package com.noah.mg.game.mode.zombiesurvival;

import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.player.SoundUtil;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;

@RequiredArgsConstructor
public class GunData {

    public static GunData of(String key, ItemStack item, Gun gun, SlimePlayer player) {
        return new GunData(key, player.getPlayer(), item, gun, gun.getAmmo());
    }

    @Getter @NonNull private String key;
    @Getter @NonNull private Player owner;
    @NonNull private ItemStack itemStack;
    @NonNull private Gun gun;
    @NonNull private int ammo;
    private int reload = 0;

    public void fire() {
        if (this.isReloading()) {
            SoundUtil.send(this.owner.getLocation(), Sound.ENTITY_VILLAGER_WORK_TOOLSMITH, 2f, 0.5f);
            return;
        }

        if (!this.isAmmo()) {
            SoundUtil.send(this.owner.getLocation(), Sound.ENTITY_VILLAGER_WORK_TOOLSMITH, 2f, 0.5f);
            return;
        }

        this.gun.fire(this.owner, this.owner.getEyeLocation());
        this.reload();
    }

    public void tick() {
        if (this.isReloading()) this.reload--;
        PlayerInventory inventory = this.owner.getInventory();

        int slot = inventory.first(this.itemStack);
        if (slot == -1) return;

        if (this.itemStack.getAmount() != this.ammo) {
            if (this.isAmmo()) this.itemStack.setAmount(this.ammo);
            this.owner.updateInventory();
        }

        if (this.itemStack.getItemMeta() instanceof Damageable damageable) {
            damageable.setDamage((int) ((this.reload / (double) this.gun.getReload()) * this.itemStack.getType().getMaxDurability()));
            this.itemStack.setItemMeta(damageable);
            inventory.setItem(slot, this.itemStack);
            this.owner.updateInventory();
        }
    }

    public void reload() {
        this.reload = this.gun.getReload();
        this.ammo--;
    }

    public void addAmmo(int amount) {
        this.ammo += amount;
    }

    public boolean isReloading() {
        return this.reload > 0;
    }
    public boolean isAmmo() {
        return this.ammo > 0;
    }

}
