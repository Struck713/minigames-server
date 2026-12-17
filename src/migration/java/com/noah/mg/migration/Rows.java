package com.noah.mg.migration;

import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.punish.Punishment;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Plain rows read from the legacy collections. Nothing here is written to Postgres yet. */
final class Rows {

    private Rows() { }

    record NameRow(UUID uuid, String name, List<String> previous) { }

    record TimeRow(long online, long last) { }

    record RewardRow(long next, long last, int streak) { }

    record GameRow(String game, int played, int won) { }

    record StatsRow(UUID uuid, TimeRow time, RewardRow rewards, List<GameRow> games) { }

    record KitRow(UUID uuid, String game, String defaultKit, List<String> owned) { }

    record OwnedCosmetic(String name, String type) { }

    /** {@code active} is keyed by the legacy lower-case type key, such as "hat". */
    record CosmeticRow(UUID uuid, Map<String, String> active, List<OwnedCosmetic> owned) { }

    record FriendRow(UUID uuid, List<UUID> friends, List<UUID> requests, List<UUID> sentRequests) { }

    record PunishmentRow(UUID uuid, Punishment ban, Punishment mute, List<Punishment> warnings) { }

    record MessageRow(String type, List<String> items) { }

    record SourceData(
            List<SlimePlayer> players,
            List<NameRow> names,
            List<StatsRow> statistics,
            List<KitRow> kits,
            List<CosmeticRow> cosmetics,
            List<FriendRow> friends,
            List<PunishmentRow> punishments,
            List<LogData> logs,
            List<MessageRow> messages
    ) { }

}
