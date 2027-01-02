package com.noah.mg.database;


class PostgresPunishmentRepositoryTest extends PunishmentRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
