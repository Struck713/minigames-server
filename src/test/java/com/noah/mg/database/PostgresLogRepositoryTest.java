package com.noah.mg.database;


class PostgresLogRepositoryTest extends LogRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
