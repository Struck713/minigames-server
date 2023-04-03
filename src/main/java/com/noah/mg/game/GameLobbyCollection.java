package com.noah.mg.game;

import com.noah.mg.game.map.MapStore;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;

@Getter
public class GameLobbyCollection extends ArrayList<GameLobby> {

    private GameItems item;
    private MapStore mapStore;
    @Setter private boolean boosted;

    public GameLobbyCollection(GameItems item) {
        this.item = item;
        this.boosted = false;
        this.mapStore = new MapStore(this.item);
    }

//    public void reload() {
//        this.mapStore = new MapStore(this.item);
//        for (GameLobby lobby : this) lobby.setMapStore(this.mapStore);
//    }

}
