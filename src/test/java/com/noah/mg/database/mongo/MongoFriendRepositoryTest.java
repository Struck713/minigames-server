package com.noah.mg.database.mongo;

import com.noah.mg.database.contract.FriendRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class MongoFriendRepositoryTest extends FriendRepositoryContract {

    @Override
    protected DataStore newStore() {
        return MongoContracts.newStore();
    }

}
