package com.noah.mg.database;


class PostgresCosmeticRepositoryTest extends CosmeticRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
