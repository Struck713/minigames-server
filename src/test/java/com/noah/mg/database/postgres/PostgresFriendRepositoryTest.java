package com.noah.mg.database.postgres;

import com.noah.mg.database.contract.FriendRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class PostgresFriendRepositoryTest extends FriendRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
