package com.noah.mg.database.postgres;

import com.noah.mg.database.contract.KitRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class PostgresKitRepositoryTest extends KitRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
