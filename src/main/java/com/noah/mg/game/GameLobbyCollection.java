package com.noah.mg.game;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;

public class GameLobbyCollection extends ArrayList<GameLobby> {

    @Getter @Setter
    private boolean boosted;

    public GameLobbyCollection() {
        this.boosted = false;
    }

}
