package com.noah.smg.data;

import com.noah.smg.util.ServerConstants;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.UUID;

public class PlayerData {
    private UUID uuid;
    private File file;
    private YamlConfiguration configuration;

    public PlayerData(final UUID uuid) {
        this.uuid = uuid;
        this.file = new File(ServerConstants.PLAYER_DATA_LOCATION, uuid.toString() + ".yml");
        this.configuration = new YamlConfiguration();
    }

    public void load() {
        if (!ServerConstants.PLAYER_DATA_LOCATION.exists()) {
            ServerConstants.PLAYER_DATA_LOCATION.mkdirs();
        }
        if (!this.file.exists()) {
            try {
                this.file.createNewFile();
            } catch (Exception ex) {
            }
        }
        try {
            this.configuration.load(this.file);
        } catch (Exception ex2) {
        }
    }

    public String getString(final String path, final String defaultValue) {
        if (!this.configuration.isString(path)) {
            this.set(path, defaultValue);
            return defaultValue;
        }
        return this.configuration.getString(path);
    }

    public int getInt(final String path, final int defaultValue) {
        if (!this.configuration.isInt(path)) {
            this.set(path, defaultValue);
            return defaultValue;
        }
        return this.configuration.getInt(path);
    }

    public void set(final String path, final Object object) {
        this.configuration.set(path, object);
    }

    public void save() {
        try {
            this.configuration.save(this.file);
        } catch (Exception ex) {
        }
    }

    public void unload() {
        this.configuration = null;
        this.file = null;
        this.uuid = null;
    }
}
