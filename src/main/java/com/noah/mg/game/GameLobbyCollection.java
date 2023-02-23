package com.noah.mg.game;

import com.noah.mg.game.map.MapStore;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;

@Getter
public class GameLobbyCollection extends ArrayList<GameLobby> {

    @Getter @Setter
    private boolean boosted;
    private MapStore mapStore;

    public GameLobbyCollection(GameItems item) {
        this.boosted = false;
        this.mapStore = new MapStore(item);
    }

}
