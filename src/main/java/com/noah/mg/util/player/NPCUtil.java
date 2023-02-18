package com.noah.mg.util.player;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Random;
import java.util.UUID;

public class NPCUtil {

    public static org.apache.commons.lang3.tuple.Pair<UUID, Integer> createNPCForPlayer(Player player, Location location, String name, String skin, String skinSignature) {
        final ProtocolManager pm = ProtocolLibrary.getProtocolManager();

        int id = new Random().nextInt(1000);
        WrappedGameProfile profile = new WrappedGameProfile(UUID.randomUUID(), name);
        profile.getProperties().put("textures", new WrappedSignedProperty("textures", skin, skinSignature));

        PlayerInfoData playerInfoData = new PlayerInfoData(profile, 0, EnumWrappers.NativeGameMode.CREATIVE, WrappedChatComponent.fromText(name));

        PacketContainer playOutPlayerInfo = pm.createPacket(PacketType.Play.Server.PLAYER_INFO);
        playOutPlayerInfo.getPlayerInfoActions().write(0, EnumSet.of(EnumWrappers.PlayerInfoAction.ADD_PLAYER));
        playOutPlayerInfo.getPlayerInfoDataLists().write(1, Collections.singletonList(playerInfoData));

        PacketContainer playOutNamedSpawn = pm.createPacket(PacketType.Play.Server.NAMED_ENTITY_SPAWN);
        playOutNamedSpawn.getIntegers().write(0, id);
        playOutNamedSpawn.getUUIDs().write(0, profile.getUUID());

        playOutNamedSpawn.getDoubles()
                .write(0, location.getX())
                .write(1, location.getY())
                .write(2, location.getZ());
        playOutNamedSpawn.getBytes()
                .write(0, (byte) ((int) (location.getYaw() * 256.0F / 360.0F)))
                .write(1, (byte) ((int) (location.getPitch() * 256.0F / 360.0F)));

        pm.sendServerPacket(player, playOutPlayerInfo);
        pm.sendServerPacket(player, playOutNamedSpawn);

        return org.apache.commons.lang3.tuple.Pair.of(profile.getUUID(), id);
    }

    public static void makeNPCSleep() {
        final ProtocolManager pm = ProtocolLibrary.getProtocolManager();
    }

}
