package com.noah.mg.database.mongo;

import com.noah.mg.database.contract.CosmeticRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class MongoCosmeticRepositoryTest extends CosmeticRepositoryContract {

    @Override
    protected DataStore newStore() {
        return MongoContracts.newStore();
    }

}
