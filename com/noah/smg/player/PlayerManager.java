package com.noah.smg.player;

import com.noah.smg.data.PlayerData;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.UUID;

public class PlayerManager {
    private ArrayList<ConnectedPlayer> connectedPlayers;

    public PlayerManager() {
        this.connectedPlayers = new ArrayList<ConnectedPlayer>();
    }

    public ConnectedPlayer getByUUID(final UUID uuid) {
        for (final ConnectedPlayer player : this.connectedPlayers) {
            if (player.getUUID().equals(uuid)) {
                return player;
            }
        }
        return null;
    }

    public ConnectedPlayer getByPlayer(final Player player) {
        return this.getByUUID(player.getUniqueId());
    }

    public ConnectedPlayer getByName(final String name) {
        for (final ConnectedPlayer player : this.connectedPlayers) {
            final Player bukkitPlayer = player.getPlayer();
            if (bukkitPlayer.getName().equalsIgnoreCase(name)) {
                return player;
            }
        }
        return null;
    }

    public ConnectedPlayer load(final UUID uuid) {
        final PlayerData data = new PlayerData(uuid);
        data.load();
        final int coins = data.getInt("player.coins", 0);
        final int power = data.getInt("player.rank", 0);
        final Rank rank = Rank.getByPower(power);
        data.save();
        data.unload();
        final ConnectedPlayer connectedPlayer = new ConnectedPlayer(uuid, rank, coins);
        this.connectedPlayers.add(connectedPlayer);
        return connectedPlayer;
    }

    public void save(final ConnectedPlayer player) {
        final UUID uuid = player.getUUID();
        final PlayerData data = new PlayerData(uuid);
        data.set("player.coins", player.getCoins());
        data.set("player.rank", player.getRank().getPower());
        data.save();
        data.unload();
        this.connectedPlayers.remove(player);
    }

    public void sendStaffMessage(final Rank lowest, final String module, final String message) {
        final String staffMessage = Lang.get(ChatColor.RED + module, ChatColor.ITALIC + message);
        for (final ConnectedPlayer player : this.connectedPlayers) {
            if (player.getRank().getPower() > lowest.getPower()) {
                player.getPlayer().sendMessage(staffMessage);
            }
        }
    }

    public ArrayList<ConnectedPlayer> getConnectedPlayers() {
        return this.connectedPlayers;
    }
}
