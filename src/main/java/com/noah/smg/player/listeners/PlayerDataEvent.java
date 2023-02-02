package com.noah.smg.player.listeners;

import com.noah.smg.player.data.PlayerData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@AllArgsConstructor
@Getter
public class PlayerDataEvent extends Event {

    public enum Status {

        JOIN_SERVER,
        JOIN_GAME,
        QUIT_SERVER,
        QUIT_GAME

    }

    private static final HandlerList handlers = new HandlerList();

    private PlayerData playerData;
    private Status status;

    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}
