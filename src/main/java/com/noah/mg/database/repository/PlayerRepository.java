package com.noah.mg.database.repository;

import com.noah.mg.player.SlimePlayer;

import java.util.UUID;

public interface PlayerRepository {

    /** @return the stored player, or {@code null} if none exists. */
    SlimePlayer find(UUID uuid);

    void save(SlimePlayer player);

}
