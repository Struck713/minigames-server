package com.noah.smg.game.games.boatrace.kits;

import com.noah.smg.game.kit.Kit;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import org.bukkit.Material;
import org.bukkit.entity.Boat;

public class DefaultKit extends Kit {

    private Boat.Type boatType;

    public DefaultKit(Boat.Type boatType) {
        super(Lang.capitalizeFirst(boatType.name()) + " Boat", "Beats walking", boatType.getMaterial());
        this.boatType = boatType;
    }

    @Override
    public void apply(PlayerData player) {

    }

    @Override
    public void activate(PlayerData player) {

    }

    @Override
    public void update() {

    }

    public Boat.Type getBoatType() {
        return this.boatType;
    }
}
