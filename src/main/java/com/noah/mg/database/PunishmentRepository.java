package com.noah.mg.database;

import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentData;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;

public class PunishmentRepository {

    private final DataSource dataSource;

    public PunishmentRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** @return the stored punishments, empty if the player has none. Never {@code null}. */
    public PunishmentData find(UUID uuid) {
        List<Punishment> stored = Db.query(this.dataSource, """
                SELECT type, issuer_uuid, issuer_name, reason, issued, expires
                FROM punishments WHERE player = ? ORDER BY id
                """, PunishmentRepository::read, uuid);

        Punishment ban = null;
        Punishment mute = null;
        List<Punishment> warnings = new ArrayList<>();
        for (Punishment punishment : stored) {
            switch (punishment.getPunishmentType()) {
                case BAN -> ban = punishment;
                case MUTED -> mute = punishment;
                case WARNING -> warnings.add(punishment);
                default -> { }
            }
        }
        return new PunishmentData(ban, mute, warnings);
    }

    public void setBan(UUID uuid, Punishment ban) {
        replace(uuid, ban, Punishment.Type.BAN);
    }

    public void clearBan(UUID uuid) {
        this.clear(uuid, Punishment.Type.BAN);
    }

    public void setMute(UUID uuid, Punishment mute) {
        replace(uuid, mute, Punishment.Type.MUTED);
    }

    public void clearMute(UUID uuid) {
        this.clear(uuid, Punishment.Type.MUTED);
    }

    public void addWarning(UUID uuid, Punishment warning) {
        Db.write(this.dataSource, connection -> {
            insert(connection, uuid, warning);
            return null;
        });
    }

    /** Replaces the single active ban or mute for the player. */
    private void replace(UUID uuid, Punishment punishment, Punishment.Type type) {
        Db.write(this.dataSource, connection -> {
            clear(connection, uuid, type);
            insert(connection, uuid, punishment);
            return null;
        });
    }

    private void clear(UUID uuid, Punishment.Type type) {
        Db.write(this.dataSource, connection -> {
            clear(connection, uuid, type);
            return null;
        });
    }

    private static void clear(Connection connection, UUID uuid, Punishment.Type type) throws SQLException {
        Db.execute(connection, "DELETE FROM punishments WHERE player = ? AND type = ?", uuid, type.name());
    }

    private static void insert(Connection connection, UUID uuid, Punishment punishment) throws SQLException {
        Db.execute(connection, """
                INSERT INTO punishments (player, type, issuer_uuid, issuer_name, reason, issued, expires)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                uuid, punishment.getPunishmentType().name(), punishment.getIssuerUUID(), punishment.getIssuerName(),
                punishment.getReason(), toTimestamp(punishment.getIssued()), toTimestamp(punishment.getExpiration()));
    }

    private static Punishment read(ResultSet rs) throws SQLException {
        return new Punishment(
                rs.getObject("issuer_uuid", UUID.class),
                rs.getString("issuer_name"),
                Punishment.Type.valueOf(rs.getString("type")),
                rs.getString("reason"),
                toDate(rs.getTimestamp("expires")),
                toDate(rs.getTimestamp("issued"))
        );
    }

    private static Timestamp toTimestamp(Date date) {
        return date == null ? null : new Timestamp(date.getTime());
    }

    private static Date toDate(Timestamp timestamp) {
        return timestamp == null ? null : new Date(timestamp.getTime());
    }

}
