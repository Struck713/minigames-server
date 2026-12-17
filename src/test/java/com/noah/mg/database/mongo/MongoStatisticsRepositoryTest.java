package com.noah.mg.database.mongo;

import com.noah.mg.database.contract.StatisticsRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class MongoStatisticsRepositoryTest extends StatisticsRepositoryContract {

    @Override
    protected DataStore newStore() {
        return MongoContracts.newStore();
    }

}
