package com.noah.mg.game.kit;

import com.noah.mg.player.SlimePlayer;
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

    public void apply(SlimePlayer player) {}
    public void activate(SlimePlayer player) {}
    public void update(SlimePlayer player) {}

}
