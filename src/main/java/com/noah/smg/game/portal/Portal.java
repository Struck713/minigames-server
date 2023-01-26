package com.noah.smg.game.portal;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

@Getter
public abstract class Portal {

    private Hub plugin;
    private boolean active = true;
    private Location location;

    public Portal(Hub plugin, Location location) {
        this.plugin = plugin;
        this.location = location;
    }

    public abstract void activate(PlayerData playerData);
    public abstract void spawn();
    public abstract void delete();

    public boolean isEntity(Entity entity) { return false; }
    public void onClick(PlayerData playerData) {}

    public void setActive(boolean active) {
        this.active = active;
    }

}
