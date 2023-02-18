package com.noah.mg.game.payout;

import com.noah.mg.player.data.LevelData;
import com.noah.mg.player.data.PlayerData;
import org.bukkit.ChatColor;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public enum PayoutType {

    COIN("coin", "coins", ChatColor.YELLOW, (player, value) -> player.setCoins(player.getCoins() + value)),
    CRATE("crate", "crates", ChatColor.GOLD, (player, value) -> player.setCrates(player.getCrates() + value)),
    EXPERIENCE("exp", "exp", ChatColor.GREEN, (player, value) -> { LevelData levels = player.getLevels(); levels.setExp(levels.getExp() + value); }),
    WISH("wish", "wishes", ChatColor.AQUA, (player, value) -> {});

    private String name;
    private String namePlural;
    private ChatColor color;
    private BiConsumer<PlayerData, Integer> execute;

    PayoutType(String name, String namePlural, ChatColor color, BiConsumer<PlayerData, Integer> execute) {
        this.name = name;
        this.namePlural = namePlural;
        this.color = color;
        this.execute = execute;
    }

    public void execute(PlayerData player, int value) {
        this.execute.accept(player, value);
    }

    public String getText(int value) {
        return this.color.toString() + "+" + value + " " + ((value == 1) ? this.name : this.namePlural);
    }

    public ChatColor getColor() {
        return this.color;
    }
}
