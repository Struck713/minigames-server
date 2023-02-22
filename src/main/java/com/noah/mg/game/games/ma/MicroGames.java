package com.noah.mg.game.games.ma;

import com.noah.mg.game.games.ma.games.AnimalHunt;
import com.noah.mg.util.RandomUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.ChatColor;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@AllArgsConstructor
public enum MicroGames {

    ANIMAL_HUNT(AnimalHunt.class, "Animal Hunt", "Chickens are 1 point, Pigs are 2 and Cows are 5! Player with the most points wins!");

    private Class<? extends MicroGame> clazz;
    @Getter private String name;
    @Getter private String description;

    public MicroGame newInstance() {
        try {
            return this.clazz.getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            System.out.println("Failed to initialize microgame: " + this.name);
        }
        return null;
    }

    public static List<String> describe() {
        return Arrays.stream(MicroGames.values())
                .map(game -> ChatColor.GRAY + " - " + ChatColor.AQUA + game.name + ChatColor.GRAY + " - " + game.description)
                .collect(Collectors.toList());
    };

    public static MicroGames random() {
        return RandomUtil.random(values());
    }

}
