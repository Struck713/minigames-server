package com.noah.smg.hub.entity;

import com.noah.smg.player.data.PlayerData;
import org.bukkit.entity.Entity;

public interface Interactable {

    void spawn();
    void onClick(PlayerData playerData);
    void destroy();

    boolean isEntity(Entity entity);

}
