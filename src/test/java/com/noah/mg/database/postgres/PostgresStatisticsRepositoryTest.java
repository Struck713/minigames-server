package com.noah.mg.database.postgres;

import com.noah.mg.database.contract.StatisticsRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class PostgresStatisticsRepositoryTest extends StatisticsRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
