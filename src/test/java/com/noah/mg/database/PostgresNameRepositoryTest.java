package com.noah.mg.database;


class PostgresNameRepositoryTest extends NameRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
