package com.noah.mg.player.punish;

import com.noah.mg.database.Serializable;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class PlayerPunishmentData implements Serializable<PlayerPunishmentData> {

    private List<Punishment> punishments;

    public List<Punishment> ofType(Punishment.Type type) {
        return this.getPunishments().stream()
                .filter(punishment -> punishment.getPunishmentType() == type)
                .collect(Collectors.toList());
    }

    public List<Punishment> getPunishments() {
        if (this.punishments == null || this.punishments.isEmpty()) return Collections.emptyList();
        return this.punishments;
    }

    @Override
    public Class<PlayerPunishmentData> getType() {
        return PlayerPunishmentData.class;
    }
}
