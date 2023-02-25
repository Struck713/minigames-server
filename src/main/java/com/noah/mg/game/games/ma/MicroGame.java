package com.noah.mg.game.games.ma;

import com.noah.mg.game.games.ma.games.AnimalHunt;
import com.noah.mg.game.games.ma.games.ClayRun;
import com.noah.mg.game.games.ma.games.PlatformParty;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.RandomUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public abstract class MicroGame {

    @AllArgsConstructor
    public enum Info {

        ANIMAL_HUNT(AnimalHunt.class, "Animal Hunt", "Chickens are 1 point, Pigs are 2 and Cows are 5! Player with the most points wins!"),
        PLATFORM_PARTY(PlatformParty.class, "Platform Party", "Prepare to jump to the right platform. Don't fall off!"),
        CLAY_RUN(ClayRun.class, "Clay Run", "Green, yellow, red, gone! Run around and try to make others fall into the void!");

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
            return Arrays.stream(MicroGame.Info.values())
                    .map(game -> ChatColor.GRAY + " - " + ChatColor.AQUA + game.name + ChatColor.GRAY + " - " + game.description)
                    .collect(Collectors.toList());
        };

        public static MicroGame.Info random() {
            return RandomUtil.random(values());
        }

    }

    @Getter @Setter
    private MicroArcade game;

    public abstract void init();
    public abstract void start();
    public abstract void update();
    public abstract void end();

    public boolean entityDeath(SlimePlayer player, LivingEntity entity) { return true; }
    public boolean entityDamage(SlimePlayer player, LivingEntity entity) { return true; }

    public int getClock() { return 100; }
    public boolean isEnded() { return false; }



}
