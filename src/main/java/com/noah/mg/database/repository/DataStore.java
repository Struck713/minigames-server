package com.noah.mg.database.repository;

/**
 * The storage backend, exposing one repository per domain.
 * Implementations own their connection and release it in {@link #close()}.
 */
public interface DataStore extends AutoCloseable {

    PlayerRepository players();
    NameRepository names();
    StatisticsRepository statistics();
    KitRepository kits();
    CosmeticRepository cosmetics();
    FriendRepository friends();
    PunishmentRepository punishments();
    LogRepository logs();
    MessageRepository messages();
    ParkourRepository parkour();

    @Override
    void close();

}
