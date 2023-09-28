package com.noah.mg.game.games.zombie.gun;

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
        return new GunData(key, player.getPlayer(), item, gun);
    }

    @Getter @NonNull private String key;
    @Getter @NonNull private Player owner;
    @NonNull private ItemStack itemStack;
    @NonNull private Gun gun;
    private int reload = 0;

    public void fire() {
        if (this.isReloading()) {
            SoundUtil.send(this.owner.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 2f, 0.5f);
            return;
        }

        this.gun.fire(this.owner.getEyeLocation());
        this.reload();
    }

    public void tick() {
        if (this.isReloading()) this.reload--;
        PlayerInventory inventory = this.owner.getInventory();

        int slot = inventory.first(this.itemStack);
        if (this.itemStack.getItemMeta() instanceof Damageable damageable) {
            damageable.setDamage((int) ((this.reload / (double) this.gun.getReload()) * this.itemStack.getType().getMaxDurability()));
            this.itemStack.setItemMeta(damageable);
            inventory.setItem(slot, this.itemStack);
            this.owner.updateInventory();
        }
    }

    public void reload() {
        this.reload = this.gun.getReload();
    }

    public boolean isReloading() {
        return this.reload > 0;
    }
}
