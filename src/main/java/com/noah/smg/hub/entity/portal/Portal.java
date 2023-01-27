package com.noah.smg.hub.entity.portal;

import com.noah.smg.Hub;
import com.noah.smg.hub.entity.Interactable;
import com.noah.smg.player.data.PlayerData;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

@Getter
public abstract class Portal implements Interactable {

    private Hub plugin;
    private boolean active = true;
    private Location location;

    public Portal(Hub plugin, Location location) {
        this.plugin = plugin;
        this.location = location;
    }

    public abstract void activate(PlayerData playerData);
    public abstract void spawn();
    public abstract void destroy();

    public boolean isEntity(Entity entity) { return false; }
    public void onClick(PlayerData playerData) {}

    public void setActive(boolean active) {
        this.active = active;
    }

}
