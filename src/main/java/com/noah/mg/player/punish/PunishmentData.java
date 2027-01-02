package com.noah.mg.player.punish;

import lombok.Getter;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

public class PunishmentData {

    @Getter private Punishment ban;
    @Getter private Punishment mute;
    private List<Punishment> warnings;

    public PunishmentData(Punishment ban, Punishment mute, List<Punishment> warnings) {
        this.ban = ban;
        this.mute = mute;
        this.warnings = warnings;
    }

    public boolean isBanned() {
        return this.ban != null && this.ban.isActive(Instant.now());
    }

    public boolean isMuted() {
        return this.mute != null && this.mute.isActive(Instant.now());
    }

    public List<Punishment> getWarnings() {
        if (this.warnings == null || this.warnings.isEmpty()) return Collections.emptyList();
        return this.warnings;
    }
}
