package com.noah.smg.util;

import com.noah.smg.player.ConnectedPlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;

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

    public static void send(final Player player, final Sound sound, final float pitch, final float volume) {
        player.playSound(player.getLocation(), sound, pitch, volume);
    }

    public static void sendAll(final ArrayList<ConnectedPlayer> players, final Sound sound, final float pitch, final float volume) {
        for (final ConnectedPlayer player : players) {
            send(player, sound, pitch, volume);
        }
    }
}
