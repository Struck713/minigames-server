package com.noah.smg.util.inventory.button;

import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.inventory.InventoryBuilder;
import org.bukkit.event.inventory.ClickType;

public class ButtonClickEvent {
    private InventoryBuilder builder;
    private Button clicked;
    private ClickType clickType;
    private PlayerData connectedPlayer;

    public ButtonClickEvent(final InventoryBuilder builder, final Button clicked, final ClickType clickType, final PlayerData connectedPlayer) {
        this.builder = builder;
        this.clicked = clicked;
        this.clickType = clickType;
        this.connectedPlayer = connectedPlayer;
    }

    public InventoryBuilder getBuilder() {
        return this.builder;
    }

    public Button getButton() {
        return this.clicked;
    }

    public ClickType getClickType() {
        return this.clickType;
    }

    public PlayerData getClient() {
        return this.connectedPlayer;
    }
}
