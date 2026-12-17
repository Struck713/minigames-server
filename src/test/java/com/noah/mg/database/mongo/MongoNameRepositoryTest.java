package com.noah.mg.database.mongo;

import com.noah.mg.database.contract.NameRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class MongoNameRepositoryTest extends NameRepositoryContract {

    @Override
    protected DataStore newStore() {
        return MongoContracts.newStore();
    }

}
