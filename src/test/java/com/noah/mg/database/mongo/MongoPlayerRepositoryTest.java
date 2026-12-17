package com.noah.mg.database.mongo;

import com.noah.mg.database.contract.PlayerRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class MongoPlayerRepositoryTest extends PlayerRepositoryContract {

    @Override
    protected DataStore newStore() {
        return MongoContracts.newStore();
    }

}
