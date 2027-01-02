package com.noah.mg.database;


class PostgresPlayerRepositoryTest extends PlayerRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
