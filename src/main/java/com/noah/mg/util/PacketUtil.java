package com.noah.mg.util;

import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;

import java.util.List;

public class PacketUtil {

    /** What an entity metadata packet carries, which is no longer the watcher itself. */
    public static List<WrappedDataValue> dataValues(WrappedDataWatcher watcher) {
        return watcher.getWatchableObjects().stream()
                // ProtocolLib has no serializer for some of a real entity's values
                .filter(entry -> entry != null && entry.getWatcherObject() != null && entry.getWatcherObject().getSerializer() != null)
                .map(entry -> new WrappedDataValue(entry.getWatcherObject().getIndex(), entry.getWatcherObject().getSerializer(), entry.getRawValue()))
                .toList();
    }

}
