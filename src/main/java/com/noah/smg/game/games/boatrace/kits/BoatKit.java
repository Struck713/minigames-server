package com.noah.smg.game.games.boatrace.kits;

import com.noah.smg.game.kit.Kit;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import org.bukkit.Material;
import org.bukkit.entity.Boat;

public class BoatKit extends Kit {

    private Boat.Type boatType;

    public BoatKit(Boat.Type boatType, Material material, String name, String description, int price) {
        super(name, description, material, price);
        this.boatType = boatType;
    }

    @Override
    public void apply(PlayerData player) {

    }

    @Override
    public void activate(PlayerData player) {

    }

    @Override
    public void update(PlayerData player) {

    }

    public Boat.Type getBoatType() {
        return this.boatType;
    }
}
