package com.noah.mg.util.item;

/** What an item handed out by the plugin is, stored on the item so that its name can change freely. */
public enum ItemId {
    HUB_COSMETICS,
    HUB_GAME_SELECTOR,
    HUB_FRIENDS,
    HUB_PROFILE,
    LOBBY_VOTE,
    LOBBY_KITS,
    LOBBY_HOW_TO_PLAY,
    MURDER_MYSTERY_KNIFE,
    MURDER_MYSTERY_GUN,
    MURDER_MYSTERY_PARTS,
    MURDER_MYSTERY_CRAFTING,
    ICE_BALL_LEAPING_AXE,
    ICE_BALL_HOT_SWAP,
    BLOCK_HUNT_CHANGE_BLOCK,
    BLOCK_HUNT_TAUNT,
    ZOMBIE_SURVIVAL_BULLET,
    ZOMBIE_SURVIVAL_SHELLS;

    static ItemId fromStored(String stored) {
        for (ItemId id : values()) {
            if (id.name().equals(stored)) return id;
        }
        return null;
    }
}
