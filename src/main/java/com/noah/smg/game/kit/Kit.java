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
    private int price;

    public Kit(String name, String description, Material material) {
        this(name, description, material, 0);
    }

    public abstract void apply(PlayerData player);
    public abstract void activate(PlayerData player);
    public abstract void update(PlayerData player);

}
