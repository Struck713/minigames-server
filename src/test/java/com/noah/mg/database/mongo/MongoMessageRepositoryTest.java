package com.noah.mg.database.mongo;

import com.noah.mg.database.contract.MessageRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class MongoMessageRepositoryTest extends MessageRepositoryContract {

    @Override
    protected DataStore newStore() {
        return MongoContracts.newStore();
    }

}
