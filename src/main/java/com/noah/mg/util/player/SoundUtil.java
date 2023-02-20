package com.noah.mg.util.player;

import com.noah.mg.player.data.PlayerData;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SoundUtil {

    public static void send(final PlayerData player, final Sound sound) {
        send(player.toBukkit(), sound);
    }

    public static void send(final PlayerData player, final Sound sound, final float pitch, final float volume) {
        send(player.toBukkit(), sound, pitch, volume);
    }

    public static void send(final Player player, final Sound sound) {
        send(player, sound, 1.0f, 1.0f);
    }

    public static void send(Player player, Sound sound, float pitch, float volume) {
        player.playSound(player.getLocation(), sound, pitch, volume);
    }

    public static void sendAll(List<PlayerData> players, Sound sound, float pitch, float volume) {
        for (final PlayerData player : players) {
            send(player, sound, pitch, volume);
        }
    }

    public static void send(Location location, Sound sound, float pitch, float volume) {
        location.getWorld().playSound(location, sound, pitch, volume);
    }

    public static void send(Location location, Sound sound) {
        send(location, sound, 1f, 1f);
    }

    public static List<Sound> find(String name) {
        return Arrays.stream(Sound.values())
                .filter(sound -> sound.name().toLowerCase().contains(name))
                .collect(Collectors.toList());
    }

}
