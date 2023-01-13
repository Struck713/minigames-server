package com.noah.smg.game.kit;

import com.noah.smg.player.data.PlayerData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Material;

@Getter
@AllArgsConstructor
public abstract class Kit {

    private String name;
    private String description;
    private Material material;

    public abstract void apply(PlayerData player);
    public abstract void activate(PlayerData player);
    public abstract void update();

}
