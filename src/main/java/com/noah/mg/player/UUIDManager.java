package com.noah.mg.player;

import com.noah.mg.database.repository.NameRepository;
import org.bukkit.Bukkit;
import org.bukkit.profile.PlayerProfile;

import java.util.UUID;
import java.util.regex.Pattern;

public class UUIDManager {

    public static final Pattern UUID_PATTERN = Pattern.compile("[a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12}");

    private final NameRepository names;

    public UUIDManager(NameRepository names) {
        this.names = names;
    }

    public void record(UUID uuid, String name) {
        String storedName = this.getName(uuid);
        if (storedName == null) {
            this.names.insert(uuid, name);
            return;
        }

        if (storedName.equals(name)) return;
        this.names.rename(uuid, storedName, name);
    }

    public String getName(UUID uuid) {
        return this.names.findName(uuid);
    }

    public UUID getUUID(String name) {
        return this.names.findUuid(name);
    }

    public PlayerProfile getPlayerProfile(UUID uuid) {
        String name = this.names.findName(uuid);
        if (name == null) return null;
        return Bukkit.createPlayerProfile(uuid, name);
    }

}
