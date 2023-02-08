package com.noah.smg.game.games.iceball;

import com.noah.smg.ServerConstants;
import com.noah.smg.game.Game;
import com.noah.smg.game.games.dogfight.DogfightScoreboard;
import com.noah.smg.game.games.dogfight.kits.BomberKit;
import com.noah.smg.game.games.dogfight.kits.DefaultKit;
import com.noah.smg.game.kit.KitManager;
import org.bukkit.ChatColor;

public class IceBall extends Game {

    public IceBall() {
        this.setName("Ice Ball");
        this.setShortName("IB");
        this.setInformation(
                ChatColor.WHITE + "Shoot the ground to slowly break it and spleef other players!"
        );

        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(240);
        this.setGameScoreboard(new IceBallScoreboard(this));

        this.setKitManager(new KitManager(
                this,
                new DefaultKit(),
                new BomberKit()
        ));
    }

    @Override
    public void load() {

    }

    @Override
    public void start() {

    }

    @Override
    public void update() {

    }

    @Override
    public void stop() {

    }

}
