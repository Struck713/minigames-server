package com.noah.smg.game.kit;

import com.noah.smg.player.ConnectedPlayer;
import org.bukkit.Material;

public abstract class Kit {

    private String name;
    private String description;
    private Material material;

    public abstract void apply(ConnectedPlayer player);
    public abstract void activate(ConnectedPlayer player);
    public abstract void update();

}
