package com.noah.mg.database;


class PostgresKitRepositoryTest extends KitRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
