package com.noah.mg.game.kit;

import com.noah.mg.player.data.PlayerData;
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

    public void apply(PlayerData player) {}
    public void activate(PlayerData player) {}
    public void update(PlayerData player) {}

}
