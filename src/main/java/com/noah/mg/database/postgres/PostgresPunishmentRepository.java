package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.PunishmentRepository;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentData;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

class PostgresPunishmentRepository implements PunishmentRepository {

    private final DataSource dataSource;
    private final PostgresPlayerRepository playersRepository;

    PostgresPunishmentRepository(DataSource dataSource, PostgresPlayerRepository playersRepository) {
        this.dataSource = dataSource;
        this.playersRepository = playersRepository;
    }

    @Override
    public PunishmentData find(UUID uuid) {
        return Db.read(this.dataSource, connection -> {
            // Like the Mongo store, data exists once the player has been written to, even if
            // every punishment has since been revoked.
            if (!this.playersRepository.exists(connection, uuid)) return null;

            Punishment ban = null;
            Punishment mute = null;
            List<Punishment> warnings = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT type, issuer_uuid, issuer_name, reason, issued, expires "
                            + "FROM punishments WHERE player = ? ORDER BY id")) {
                statement.setObject(1, uuid);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        Punishment punishment = read(rs);
                        switch (punishment.getPunishmentType()) {
                            case BAN -> ban = punishment;
                            case MUTED -> mute = punishment;
                            case WARNING -> warnings.add(punishment);
                            default -> { }
                        }
                    }
                }
            }
            return new PunishmentData(ban, mute, warnings);
        });
    }

    @Override
    public void setBan(UUID uuid, Punishment ban) {
        replace(uuid, ban, Punishment.Type.BAN);
    }

    @Override
    public void clearBan(UUID uuid) {
        clear(uuid, Punishment.Type.BAN);
    }

    @Override
    public void setMute(UUID uuid, Punishment mute) {
        replace(uuid, mute, Punishment.Type.MUTED);
    }

    @Override
    public void clearMute(UUID uuid) {
        clear(uuid, Punishment.Type.MUTED);
    }

    @Override
    public void addWarning(UUID uuid, Punishment warning) {
        Db.write(this.dataSource, connection -> {
            this.playersRepository.ensureExists(connection, uuid);
            insert(connection, uuid, warning);
            return null;
        });
    }

    /** Replaces the single active ban or mute for the player. */
    private void replace(UUID uuid, Punishment punishment, Punishment.Type type) {
        Db.write(this.dataSource, connection -> {
            this.playersRepository.ensureExists(connection, uuid);
            clear(connection, uuid, type);
            insert(connection, uuid, punishment);
            return null;
        });
    }

    private void clear(UUID uuid, Punishment.Type type) {
        Db.write(this.dataSource, connection -> {
            this.playersRepository.ensureExists(connection, uuid);
            clear(connection, uuid, type);
            return null;
        });
    }

    private static void clear(Connection connection, UUID uuid, Punishment.Type type) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM punishments WHERE player = ? AND type = ?")) {
            statement.setObject(1, uuid);
            statement.setString(2, type.name());
            statement.executeUpdate();
        }
    }

    private static void insert(Connection connection, UUID uuid, Punishment punishment) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO punishments (player, type, issuer_uuid, issuer_name, reason, issued, expires)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """)) {
            statement.setObject(1, uuid);
            statement.setString(2, punishment.getPunishmentType().name());
            statement.setObject(3, punishment.getIssuerUUID());
            statement.setString(4, punishment.getIssuerName());
            statement.setString(5, punishment.getReason());
            statement.setTimestamp(6, toTimestamp(punishment.getIssued()));
            statement.setTimestamp(7, toTimestamp(punishment.getExpiration()));
            statement.executeUpdate();
        }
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
