package com.noah.mg.util.player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.BlockPosition;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.PlayerInfoData;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.comphenix.protocol.wrappers.WrappedGameProfile;
import com.comphenix.protocol.wrappers.WrappedSignedProperty;
import com.comphenix.protocol.wrappers.WrappedWatchableObject;
import com.noah.mg.player.SlimePlayer;

import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;

public class CorpseUtil {

    public static final String NAME = "DEAD";

    // the server counts real entity IDs up from zero, so fake ones count down from the top
    private static final AtomicInteger NEXT_ENTITY_ID = new AtomicInteger(Integer.MAX_VALUE);

    private Location location;
    private UUID uuid;
    private int entityId;

    private String skin;
    private String skinSignature;

    public CorpseUtil(Player player) {
        this.location = player.getLocation();
        this.uuid = UUID.randomUUID();
        this.entityId = NEXT_ENTITY_ID.getAndDecrement();

        WrappedGameProfile gameProfile = WrappedGameProfile.fromPlayer(player);
        WrappedSignedProperty property = gameProfile.getProperties().get("textures").stream().findFirst().orElse(null);

        this.skin = property.getValue();
        this.skinSignature = property.getSignature();
    }

    public void spawn(List<SlimePlayer> receivers) {
        final ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();

        // spawn fake player with skin
        WrappedGameProfile profile = new WrappedGameProfile(UUID.randomUUID(), NAME);
        profile.getProperties().put("textures", new WrappedSignedProperty("textures", skin, skinSignature));

        PlayerInfoData playerInfoData = new PlayerInfoData(profile, 0, EnumWrappers.NativeGameMode.CREATIVE, WrappedChatComponent.fromText(NAME));

        PacketContainer playOutPlayerInfo = protocolManager.createPacket(PacketType.Play.Server.PLAYER_INFO);
        playOutPlayerInfo.getPlayerInfoActions().write(0, EnumSet.of(EnumWrappers.PlayerInfoAction.ADD_PLAYER));
        playOutPlayerInfo.getPlayerInfoDataLists().write(1, Collections.singletonList(playerInfoData));

        PacketContainer playOutNamedSpawn = protocolManager.createPacket(PacketType.Play.Server.NAMED_ENTITY_SPAWN);
        playOutNamedSpawn.getIntegers().write(0, this.entityId);
        playOutNamedSpawn.getUUIDs().write(0, profile.getUUID());

        playOutNamedSpawn.getDoubles()
                .write(0, this.location.getX())
                .write(1, this.location.getY())
                .write(2, this.location.getZ());
        playOutNamedSpawn.getBytes()
                .write(0, (byte) 0)
                .write(1, (byte) 0);

        // make them sleep
        PacketContainer playoutMetadata = new PacketContainer(PacketType.Play.Server.ENTITY_METADATA);
        playoutMetadata.getIntegers().write(0, this.entityId);

        WrappedDataWatcher watcher = new WrappedDataWatcher();
        WrappedDataWatcher.WrappedDataWatcherObject bed = new WrappedDataWatcher.WrappedDataWatcherObject(14, WrappedDataWatcher.Registry.getBlockPositionSerializer(true));
        watcher.setObject(bed, Optional.of(BlockPosition.getConverter().getGeneric(new BlockPosition(this.location.toVector()))));

        WrappedDataWatcher.WrappedDataWatcherObject pose = new WrappedDataWatcher.WrappedDataWatcherObject(6, WrappedDataWatcher.Registry.get(EnumWrappers.getEntityPoseClass()));
        watcher.setObject(pose, EnumWrappers.EntityPose.SLEEPING);

        final List<WrappedDataValue> wrappedDataValueList = new ArrayList<>();
        for(final WrappedWatchableObject entry : watcher.getWatchableObjects()) {
            if(entry == null) continue;
            final WrappedDataWatcher.WrappedDataWatcherObject watcherObject = entry.getWatcherObject();
            wrappedDataValueList.add(
                    new WrappedDataValue(
                            watcherObject.getIndex(),
                            watcherObject.getSerializer(),
                            entry.getRawValue())
            );
        }

        playoutMetadata.getDataValueCollectionModifier().write(0, wrappedDataValueList);

        PacketContainer playOutRelMove = PacketContainer.fromPacket(
                new ClientboundMoveEntityPacket.Pos(this.entityId, (short)0, (short) -61.8, (short)0, false)
        );

        // send the packets!
        receivers.forEach(player -> {
            Player bukkitPlayer = player.toBukkit();
            protocolManager.sendServerPacket(bukkitPlayer, playOutPlayerInfo);
            protocolManager.sendServerPacket(bukkitPlayer, playOutNamedSpawn);
            protocolManager.sendServerPacket(bukkitPlayer, playoutMetadata);
            protocolManager.sendServerPacket(bukkitPlayer, playOutRelMove);
        });
    }

    public void destroy(List<SlimePlayer> receivers) {
        final ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();

        PacketContainer destroyEntity = protocolManager.createPacket(PacketType.Play.Server.ENTITY_DESTROY);
        //destroyEntity.getIntegers().write(0, ids.length);
        destroyEntity.getIntLists().write(0, Arrays.asList(this.entityId));

        receivers.forEach(player -> protocolManager.sendServerPacket(player.toBukkit(), destroyEntity));
    }

}
