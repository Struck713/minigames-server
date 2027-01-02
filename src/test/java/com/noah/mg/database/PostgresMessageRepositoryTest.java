package com.noah.mg.database;


class PostgresMessageRepositoryTest extends MessageRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
