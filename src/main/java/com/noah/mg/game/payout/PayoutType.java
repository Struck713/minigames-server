package com.noah.mg.game.payout;

import com.noah.mg.player.SlimePlayer;
import org.bukkit.ChatColor;

import java.util.function.BiConsumer;

public enum PayoutType {

    COIN("coin", "coins", ChatColor.YELLOW, (player, value) -> player.setCoins(player.getCoins() + value)),
    CRATE("crate", "crates", ChatColor.GOLD, (player, value) -> player.setCrates(player.getCrates() + value)),
    EXPERIENCE("exp", "exp", ChatColor.GREEN, SlimePlayer::addExperience),
    // Which cosmetic is up to whoever hands out the reward, so there is nothing to add here.
    COSMETIC("cosmetic", "cosmetics", ChatColor.AQUA, (player, value) -> {});

    private String name;
    private String namePlural;
    private ChatColor color;
    private BiConsumer<SlimePlayer, Integer> execute;

    PayoutType(String name, String namePlural, ChatColor color, BiConsumer<SlimePlayer, Integer> execute) {
        this.name = name;
        this.namePlural = namePlural;
        this.color = color;
        this.execute = execute;
    }

    public void execute(SlimePlayer player, int value) {
        this.execute.accept(player, value);
    }

    public String getText(int value) {
        return this.color.toString() + "+" + value + " " + ((value == 1) ? this.name : this.namePlural);
    }

    public ChatColor getColor() {
        return this.color;
    }
}
