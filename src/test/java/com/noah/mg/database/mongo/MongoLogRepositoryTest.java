package com.noah.mg.database.mongo;

import com.noah.mg.database.contract.LogRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class MongoLogRepositoryTest extends LogRepositoryContract {

    @Override
    protected DataStore newStore() {
        return MongoContracts.newStore();
    }

}
