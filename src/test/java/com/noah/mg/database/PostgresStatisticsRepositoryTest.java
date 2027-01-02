package com.noah.mg.database;


class PostgresStatisticsRepositoryTest extends StatisticsRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
