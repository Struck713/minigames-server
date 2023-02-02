package com.noah.smg.util.world;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.comphenix.protocol.wrappers.WrappedWatchableObject;
import com.noah.smg.player.data.PlayerData;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public class UpdatedArmorStand {

    private String lastText;
    private ArmorStand stand;
    private Function<PlayerData, String> update;

    public UpdatedArmorStand( Location location, String defaultName, Function<PlayerData, String> update) {
        this.update = update;
        this.lastText = defaultName;

        World world = location.getWorld();
        this.stand = world.spawn(location, ArmorStand.class);
        this.stand.setCustomName(defaultName);
        this.stand.setCustomNameVisible(true);
        this.stand.setVisible(false);
        this.stand.setGravity(false);
    }

    public void update(PlayerData playerData) {
        Player player = playerData.toBukkit();

        final ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();

        PacketContainer packet = new PacketContainer(PacketType.Play.Server.ENTITY_METADATA);
        packet.getIntegers().write(0, this.stand.getEntityId());

        WrappedDataWatcher watcher = WrappedDataWatcher.getEntityWatcher(this.stand).deepClone();
        WrappedDataWatcher.Serializer chatSerializer = WrappedDataWatcher.Registry.getChatComponentSerializer(true);
        WrappedDataWatcher.WrappedDataWatcherObject optChatFieldWatcher = new WrappedDataWatcher.WrappedDataWatcherObject(2, chatSerializer);

        String label = this.update.apply(playerData);
        Optional<Object> optChatField = Optional.of(WrappedChatComponent.fromChatMessage(label)[0].getHandle());
        watcher.setObject(optChatFieldWatcher, optChatField);
        watcher.setObject(3, true);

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

        packet.getDataValueCollectionModifier().write(0, wrappedDataValueList);

        protocolManager.sendServerPacket(player, packet);
    }

    public void destroy() {
        EntityUtil.kill(this.stand);
    }

}
