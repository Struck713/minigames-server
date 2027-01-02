package com.noah.mg.player;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.NameRepository;
import com.noah.mg.database.Pending;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

public class UUIDManager {

    public static final Pattern UUID_PATTERN = Pattern.compile("[a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12}");

    private final NameRepository repository;
    private final PlayerManager playerManager;
    private final DatabaseExecutor database;

    public UUIDManager(NameRepository repository, PlayerManager playerManager, DatabaseExecutor database) {
        this.repository = repository;
        this.playerManager = playerManager;
        this.database = database;
    }

    /** Stores the name a player joined with. */
    public void record(UUID uuid, String name) {
        this.database.write("record the name of " + uuid, () -> {
            String storedName = this.repository.findName(uuid);
            if (storedName == null) {
                this.repository.insert(uuid, name);
                return;
            }

            if (storedName.equals(name)) return;
            this.repository.rename(uuid, storedName, name);
        });
    }

    /**
     * Finds who has this name, which is the online player if there is one. Call from the main thread.
     * The result is {@code null} if nobody has it.
     */
    public Pending<UUID> findUuid(String name) {
        SlimePlayer online = this.playerManager.getByName(name);
        if (online == null) return this.findStoredUuid(name);

        UUID uuid = online.getUUID();
        return this.database.prepare("look up " + name, () -> uuid);
    }

    /** As {@link #findUuid}, but ignores who is online. Someone online may have taken the name of a player who cannot join. */
    public Pending<UUID> findStoredUuid(String name) {
        return this.database.prepare("look up " + name, () -> this.repository.findUuid(name));
    }

    /** The result is {@code null} if the player has never joined. */
    public Pending<String> findName(UUID uuid) {
        return this.database.prepare("look up " + uuid, () -> this.repository.findName(uuid));
    }

    /** In the order given. The name is {@code null} for a player who has never joined. */
    public Pending<Map<UUID, String>> findNames(Collection<UUID> uuids) {
        return this.database.prepare("look up the names of " + uuids.size() + " players", () -> {
            Map<UUID, String> names = new LinkedHashMap<>();
            for (UUID uuid : uuids) names.put(uuid, this.repository.findName(uuid));
            return names;
        });
    }

}
