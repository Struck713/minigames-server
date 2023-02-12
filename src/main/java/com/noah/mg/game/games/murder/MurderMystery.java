package com.noah.mg.game.games.murder;

import com.noah.mg.game.Game;
import com.noah.mg.game.games.murder.kits.DefaultKit;
import com.noah.mg.game.kit.KitManager;
import org.bukkit.ChatColor;

public class MurderMystery extends Game {

    @Override
    public void load() {
        this.setName("Murder Mystery");
        this.setShortName("MM");
        this.setInformation(
                "Catch the killer before it's too late!",
                ChatColor.RED + "Murderer" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Take out all of the innocent as quickly and swiftly as possible.",
                ChatColor.DARK_AQUA + "Sheriff" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Catch the murderer before it's too late.",
                ChatColor.GREEN + "Innocent" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Run for your life! Help the Sheriff find the murderer."
        );

        this.setMinPlayers(3);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(600);
        this.setGameScoreboard(new MurderMysteryScoreboard(this, this.getPlayerManager()));

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));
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
