package com.noah.smg.util.inventory.button;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.util.inventory.InventoryBuilder;
import org.bukkit.event.inventory.ClickType;

public class ButtonClickEvent {
    private InventoryBuilder builder;
    private Button clicked;
    private ClickType clickType;
    private ConnectedPlayer connectedPlayer;

    public ButtonClickEvent(final InventoryBuilder builder, final Button clicked, final ClickType clickType, final ConnectedPlayer connectedPlayer) {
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

    public ConnectedPlayer getClient() {
        return this.connectedPlayer;
    }
}
