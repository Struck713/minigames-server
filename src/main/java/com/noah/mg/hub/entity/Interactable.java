package com.noah.mg.hub.entity;

import com.noah.mg.player.SlimePlayer;
import org.bukkit.entity.Entity;

public interface Interactable {

    void spawn();
    void onClick(SlimePlayer playerData);
    void destroy();

    boolean isEntity(Entity entity);

}
