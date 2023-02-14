package com.noah.mg.player.punish;

import com.noah.mg.database.Serializable;
import lombok.Getter;

import java.util.Collections;
import java.util.List;

public class PunishmentData implements Serializable<PunishmentData> {

    @Getter private Punishment ban;
    @Getter private Punishment mute;
    private List<Punishment> warnings;

    public boolean isBanned() {
        return this.ban != null;
    }

    public boolean isMuted() {
        return this.mute != null;
    }

    public List<Punishment> getWarnings() {
        if (this.warnings == null || this.warnings.isEmpty()) return Collections.emptyList();
        return this.warnings;
    }

    @Override
    public Class<PunishmentData> getType() {
        return PunishmentData.class;
    }
}
