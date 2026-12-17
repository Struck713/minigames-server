package com.noah.mg.database.mongo;

import com.noah.mg.database.contract.KitRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class MongoKitRepositoryTest extends KitRepositoryContract {

    @Override
    protected DataStore newStore() {
        return MongoContracts.newStore();
    }

}
