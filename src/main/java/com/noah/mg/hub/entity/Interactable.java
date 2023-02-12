package com.noah.mg.hub.entity;

import com.noah.mg.player.data.PlayerData;
import org.bukkit.entity.Entity;

public interface Interactable {

    void spawn();
    void onClick(PlayerData playerData);
    void destroy();

    boolean isEntity(Entity entity);

}
