package com.noah.smg.util.player;

import com.noah.smg.player.ConnectedPlayer;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.List;

public class SoundUtil {
    public static void send(final ConnectedPlayer player, final Sound sound) {
        send(player.getPlayer(), sound);
    }

    public static void send(final ConnectedPlayer player, final Sound sound, final float pitch, final float volume) {
        send(player.getPlayer(), sound, pitch, volume);
    }

    public static void send(final Player player, final Sound sound) {
        send(player, sound, 1.0f, 1.0f);
    }

    public static void send(Player player, Sound sound, float pitch, float volume) {
        player.playSound(player.getLocation(), sound, pitch, volume);
    }

    public static void sendAll(List<ConnectedPlayer> players, Sound sound, float pitch, float volume) {
        for (final ConnectedPlayer player : players) {
            send(player, sound, pitch, volume);
        }
    }

    public static void send(Location location, Sound sound, float pitch, float volume) {
        location.getWorld().playSound(location, sound, pitch, volume);
    }

    public static void send(Location location, Sound sound) {
        location.getWorld().playSound(location, sound, 1f, 1f);
    }

}
