package com.noah.mg.game.games.zombie.gun;

import com.noah.mg.Hub;
import com.noah.mg.listeners.PlayerGameListener;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemUtil;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GunManager {

//    Pair<String, ItemStack> item = ItemUtil.addUnique(this.plugin, SINGLE_SHOT.getItem());
//                player.getInventory().addItem(item.getValue());
//                this.activeGuns.add(GunData.of(item.getKey(), item.getValue(), SINGLE_SHOT, player));
//
//    Pair<String, ItemStack> item2 = ItemUtil.addUnique(this.plugin, MULTI_SHOT.getItem());
//                player.getInventory().addItem(item2.getValue());
//                this.activeGuns.add(GunData.of(item2.getKey(), item2.getValue(), MULTI_SHOT, player));

    private Hub plugin;
    private List<GunData> guns;
    private BukkitTask reloadTask;

    public GunManager(Hub plugin) {
        this.plugin = plugin;
        this.guns = new ArrayList<>();
    }

    public void initialize() {
        this.cancelReloadTask();
        this.reloadTask = Bukkit.getScheduler().runTaskTimer(this.plugin, this::tick, 5, 5);
    }

    public void give(SlimePlayer player, Gun gun) {
        Pair<String, ItemStack> item = ItemUtil.addUnique(this.plugin, gun.getItem());
        player.getInventory().addItem(item.getValue());
        this.guns.add(GunData.of(item.getKey(), item.getValue(), gun, player));
    }

    public void giveAmmo(SlimePlayer player, int amount) {
        List<GunData> guns = this.getGuns(player);
        if (guns.isEmpty()) return;

        guns.get(0).addAmmo(amount);
        player.toBukkit().updateInventory();
    }

    public boolean handle(SlimePlayer playerData, PlayerGameListener.ClickType type, ItemStack itemStack) {
        String unique = ItemUtil.readUnique(this.plugin, itemStack);
        if (unique == null) return false;

        GunData data = this.guns.stream()
                .filter(pair -> pair.getKey().equalsIgnoreCase(unique))
                .findFirst()
                .orElse(null);

        if (data == null) return false;
        if (type == PlayerGameListener.ClickType.LEFT) return false;
        data.fire();

        return true;
    }

    public List<GunData> getGuns(SlimePlayer player) {
        return this.guns.stream()
                .filter(gun -> gun.getOwner().equals(player.toBukkit()))
                .toList();
    }

    private void tick() {
        this.guns.forEach(GunData::tick);
        guns.removeIf(item -> Objects.isNull(item.getOwner()));
    }

    public void reset() {
        this.guns.clear();
        this.cancelReloadTask();
    }

    private void cancelReloadTask() {
        if (this.reloadTask == null) return;
        this.reloadTask.cancel();
        this.reloadTask = null;
    }
}
