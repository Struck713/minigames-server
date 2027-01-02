package com.noah.mg.database;


class PostgresParkourRepositoryTest extends ParkourRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
