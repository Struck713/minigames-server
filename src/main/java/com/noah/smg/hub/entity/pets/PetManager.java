package com.noah.smg.hub.entity.pets;

import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class PetManager extends BukkitRunnable {

    private PlayerManager playerManager;

    public PetManager(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    public void create(Pet.Type type, PlayerData player) {
        Pet pet = type.newInstance();
        if (pet == null) return;
        pet.setOwner(player);
        player.setPet(pet);
    }

    @Override
    public void run() {
        for (PlayerData player : this.playerManager.getPlayers()) {
            Pet pet = player.getPet();
            if (pet == null) continue;
            pet.update();
        }
    }
}
